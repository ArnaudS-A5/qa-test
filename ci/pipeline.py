"""Contrôles des deux dépôts sans déploiement."""
import argparse
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
import json
import os
import shutil
from pathlib import Path
import subprocess
from threading import Thread
import xml.etree.ElementTree as ET

TESTS = Path(__file__).resolve().parents[1]
TEMPLATE = TESTS.with_name("qa-template")
FIXTURES = TESTS / "src/test/resources/fixtures"
COVERAGE = TEMPLATE / "qa-socle/target"
REPORT = COVERAGE / "site/jacoco/jacoco.xml"
JACOCO = "org.jacoco:jacoco-maven-plugin:0.8.13:"
SMOKE = ["NetworkRenderTest", "DiagnosticCodeTest#T7_hidden", "SecretManagerTest",
         "DataFilesIntegrationTest", "QaArchitectureTest", "ConsumerArchitectureTest", "FormReportTest"]


def maven(project, *args, log=None, expected_failure=False):
    subprocess.run(["bash", str(TEMPLATE / "mvnw"), "-B", "-ntp", f"-Dmaven.test.failure.ignore={str(expected_failure).lower()}", *args],
                   cwd=project, check=True, stdout=log, stderr=subprocess.STDOUT)


class Fixtures(SimpleHTTPRequestHandler):
    def send_head(self):
        path = Path(self.translate_path(self.path)).resolve()
        if FIXTURES not in path.parents or path.suffix != ".html":
            self.send_error(404)
            return None
        return super().send_head()


def check_serenity(test, expected, *, html=False):
    """Contrôler le rapport réel, y compris les clics répétés ou absents."""
    directory = TESTS / "target/site/serenity"
    matches = []
    for path in directory.glob("*.json"):
        report = json.loads(path.read_text(encoding="utf-8"))
        if isinstance(report, dict) and report.get("testCaseName") == "com.example.validation." + test:
            matches.append((path, report))
    if len(matches) != 1:
        raise SystemExit("Rapport Serenity absent ou ambigu pour " + test)
    path, report = matches[0]
    actual = [(step["description"], [(child["description"], child["result"])
                                     for child in step.get("children", [])])
              for step in report["testSteps"]]
    if actual != expected:
        raise SystemExit("Hiérarchie ou verdict Serenity incorrect pour " + test)
    if html:
        page = path.with_suffix(".html").read_text(encoding="utf-8")
        for index, (title, children) in enumerate(expected):
            if (f"toggleDiv('stepSection{index}')" not in page or title not in page
                    or any(name not in page for name, _ in children)):
                raise SystemExit("Étape non dépliable ou incomplète dans le rapport HTML")


CREDENTIALS = ("Renseigner les identifiants", [("Saisir — By.id: text", "SUCCESS"),
                                             ("Saisir un secret — By.id: password", "SUCCESS")])
ACCEPT = ("Cliquer — By.id: checkbox", "SUCCESS")


def check_failure_contract(browser):
    """Les scénarios négatifs doivent échouer pour le motif prévu, jamais être ignorés."""
    target = TESTS / "target"
    activate = "-Djunit.jupiter.conditions.deactivate=*DisabledCondition"
    with (target / "artifact-producer.log").open("w") as log:
        maven(TESTS, "test", "-Dtest=ArtifactProducerTest,AssertionSoftTest#T17_should_aggregated",
              "-Dqa.sync.timeout.long=3s", "-Dqa.sync.timeout.short=1s", "-Dqa.assertions.soft=true",
              activate, *browser, log=log, expected_failure=True)
    check_serenity("failure.ArtifactProducerTest", [
        CREDENTIALS,
        ("Tenter l’envoi sans bouton de validation", [
            ACCEPT, ("Cliquer — By.id: bouton-inexistant", "ERROR")]),
    ])
    evidence = target / "expected-failures"
    evidence.mkdir(exist_ok=True)
    for name, reason in [("ArtifactProducerTest", "bouton-inexistant"),
                         ("AssertionSoftTest", "2 assertion(s) souple(s) en échec")]:
        reports = list((target / "surefire-reports").glob(f"TEST-*.{name}.xml"))
        if len(reports) != 1:
            raise SystemExit("Rapport manquant ou ambigu pour " + name)
        suite = ET.parse(reports[0]).getroot()
        cases = suite.findall("testcase")
        if len(cases) != 1:
            raise SystemExit("Un seul scénario attendu pour " + name)
        issues = cases[0].findall("failure") + cases[0].findall("error")
        if len(issues) != 1 or reason not in issues[0].get("message", ""):
            raise SystemExit("Échec attendu absent ou incorrect pour " + name)
        # Isoler uniquement les échecs reconnus du bilan JUnit standard de Jenkins.
        reports[0].replace(evidence / reports[0].name)
    maven(TESTS, "test", "-Dtest=ArtifactVerifierTest", activate, *browser)


def build():
    grid = os.getenv("GRID_URL")
    bind = os.getenv("FIXTURE_BIND") or "127.0.0.1"
    host = os.getenv("FIXTURE_HOST") or bind
    if grid and host in ("127.0.0.1", "localhost", "0.0.0.0"):
        raise SystemExit("Configurer FIXTURE_BIND et FIXTURE_HOST pour les nœuds Grid")
    browser = ["-Dheadless.mode=true"]
    if grid:
        browser.extend(["-Dwebdriver.driver=remote", "-Dwebdriver.remote.url=" + grid,
                        "-Dwebdriver.remote.driver=chrome", "-Dwebdriver.autodownload=false"])
    else:
        browser.append("-Dwebdriver.driver=chrome")
        if os.getenv("CHROMEDRIVER"):
            browser.extend(["-Dwebdriver.autodownload=false",
                            "-Dwebdriver.chrome.driver=" + os.environ["CHROMEDRIVER"]])
    maven(TEMPLATE, "clean", JACOCO + "prepare-agent", "install", *browser)
    handler = partial(Fixtures, directory=str(FIXTURES))
    with ThreadingHTTPServer((bind, int(os.getenv("FIXTURE_PORT", "0"))), handler) as server:
        Thread(target=server.serve_forever, daemon=True).start()
        try:
            browser.append(f"-Dqa.fixtures.baseUrl=http://{host}:{server.server_port}")
            maven(TESTS, "clean", JACOCO + "prepare-agent", "verify",
                  "-Djacoco.destFile=" + str(COVERAGE / "jacoco.exec"), "-Djacoco.append=true",
                  "-Dtest=" + ",".join(SMOKE), *browser)
            check_serenity("reporting.FormReportTest", [
                CREDENTIALS,
                ("Choisir une option et envoyer le formulaire", [
                    ("Sélectionner par valeur — By.id: select", "SUCCESS"),
                    ACCEPT, ("Cliquer — By.id: submit", "SUCCESS")]),
                ("Vérifier la confirmation de l’envoi", [("Lire le texte — By.id: submitted", "SUCCESS")]),
            ], html=True)
            save = [("Cliquer — By.id: save", "SUCCESS"), ("Lire le texte — By.id: result", "SUCCESS")]
            check_serenity("websync.action.NetworkRenderTest", [
                ("Enregistrer une première fois et vérifier la confirmation", save),
                ("Enregistrer à nouveau et vérifier la confirmation", save),
            ], html=True)
            # Figer le rapport vert avant la production des échecs volontaires.
            shutil.make_archive(str(TESTS / "target/serenity-smoke"), "zip", TESTS / "target/site/serenity")
            check_failure_contract(browser)
        finally:
            server.shutdown()
    suites = [ET.parse(p).getroot() for p in (TESTS / "target/surefire-reports").glob("TEST-*.xml")]
    if any(int(s.get("errors")) or int(s.get("failures")) for s in suites):
        raise SystemExit("Échecs dans les rapports Surefire")
    for item in [*SMOKE, "ArtifactVerifierTest"]:
        if not any(s.get("name", "").split(".")[-1] == item.split("#")[0]
                   and int(s.get("tests")) > 0 and int(s.get("skipped")) == 0 for s in suites):
            raise SystemExit("Test absent ou ignoré : " + item)
    maven(TEMPLATE, "-pl", "qa-socle", JACOCO + "report")
    if not REPORT.is_file():
        raise SystemExit("Rapport JaCoCo absent")


def sonar():
    if not os.getenv("SONAR_URL") or not os.getenv("SONAR_TOKEN"):
        raise SystemExit("SONAR_URL et SONAR_TOKEN requis")
    failed = []
    for project, key in [(TEMPLATE, "TEMPLATE_KEY"), (TESTS, "TESTS_KEY")]:
        try:
            maven(project, "org.sonarsource.scanner.maven:sonar-maven-plugin:5.8.0.7211:sonar",
                  "-Dsonar.host.url=" + os.environ["SONAR_URL"],
                  "-Dsonar.projectKey=" + os.getenv(key, project.name),
                  "-Dsonar.coverage.jacoco.xmlReportPaths=" + str(REPORT),
                  "-Dsonar.qualitygate.wait=true", "-Dsonar.qualitygate.timeout=300")
        except subprocess.CalledProcessError:
            failed.append(project.name)
    if failed:
        raise SystemExit("Échec analyse ou Quality Gate : " + ", ".join(failed))


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("step", choices=["build", "sonar"])
    step = parser.parse_args().step
    (build if step == "build" else sonar)()
