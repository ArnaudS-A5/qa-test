# Validation du socle

Cloner `qa-template` et `qa-test` côte à côte sur `feature/package-by-feature`.
Prévoir Linux, Bash, un JDK 21, Python 3.9+ et un accès aux dépendances Maven.
Le script utilise le wrapper du socle. Depuis `qa-test`, lancer en local avec Chrome ou Chromium
et un ChromeDriver compatible (omettre `CHROMEDRIVER` pour la résolution automatique).

```bash
CHROMEDRIVER="$(command -v chromedriver)" python3 ci/pipeline.py build
```

Le script installe le socle dans le dépôt Maven local avec ses tests puis exécute
`NetworkRenderTest`, `DiagnosticCodeTest#T7_hidden`, `SecretManagerTest`,
`DataFilesIntegrationTest`, `QaArchitectureTest`, `ConsumerArchitectureTest` et `FormReportTest`. Un échec, une classe absente ou un test
ignoré bloque la suite. La CI vérifie aussi deux échecs volontaires. T17 doit produire exactement deux assertions
agrégées et T18 doit échouer sur le bouton absent. Leurs rapports XML ne quittent le
bilan JUnit standard qu’après vérification du motif. Ils sont conservés dans
`target/expected-failures`. Une dernière passe exécute `ArtifactVerifierTest` sur les
fichiers KO et le journal live. Un test attendu en échec qui passe fait échouer le job.
JaCoCo cumule la couverture du socle des deux exécutions sous
`qa-template/qa-socle/target/site/jacoco/`. Le projet consommateur contient les tests.

Le contrôle du rapport Serenity compare les trois étapes et les six sous-étapes du formulaire
dans le JSON, puis vérifie la présence des commandes de dépliage et des libellés dans le HTML.
Pour `NetworkRenderTest`, chacune des deux sauvegardes doit produire exactement un clic et une
lecture dans le rapport. La page vérifie la fin de la requête et les Steps contrôlent les
valeurs successives de la confirmation.
Jenkins archive `qa-test/target/serenity-smoke.zip` avant tout ajout des scénarios négatifs.
Après extraction, ouvrir `index.html`. Le contrôle séparé de T18 vérifie le verdict du clic
sous l’étape d’envoi et l’absence de doublon après attente.

## Grid

Renseigner `GRID_URL` pour une session Chrome distante, `FIXTURE_BIND` avec une adresse de
l'agent accessible depuis les nœuds et `FIXTURE_HOST` avec son DNS ou IP joignable.
Le serveur HTTP temporaire ne sert que les fichiers HTML du répertoire des fixtures via
`qa.fixtures.baseUrl`. Limiter le port aux nœuds du Grid. Avec `FIXTURE_PORT=0`,
le système attribue un port libre. Choisir un port fixe si le pare-feu le requiert.

## Jenkins et SonarQube

Créer un pipeline depuis le SCM de `qa-test` sur la branche ci-dessus, chemin `Jenkinsfile`.
Utiliser un agent Linux de confiance avec dépôt Maven isolé, plugins Git, JUnit et Credentials
Binding. Créer le secret texte Jenkins `sonarqube-ci` et définir `SONAR_URL` dans l’environnement
de l’agent. Seuls les mainteneurs doivent pouvoir changer cette destination ou les branches
analysées avec le jeton. Renseigner les clés de projets `TEMPLATE_KEY` et `TESTS_KEY`.

En local, après le build, fournir les mêmes variables et injecter `SONAR_TOKEN` via le
gestionnaire de secrets puis lancer `python3 ci/pipeline.py sonar`. Chaque analyse attend
son Quality Gate pendant cinq minutes au maximum. Tout échec rend le job rouge.
Aucun déploiement ni correctif de sources ne fait partie du job.
