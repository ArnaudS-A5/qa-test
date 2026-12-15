package com.example.validation.failure;

import com.example.qa.secret.Secret;
import com.example.validation.steps.FormSteps;
import net.serenitybdd.annotations.Steps;
import org.openqa.selenium.JavascriptExecutor;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static net.serenitybdd.core.Serenity.getDriver;

/**
 * PHASE 1 — PRODUCTEUR d'artefacts KO (support de T18, T19, T20, T23).
 *
 * <p>Ce test échoue <b>volontairement</b> APRÈS avoir rempli un {@code input[type=password]}, sur la
 * fixture {@code form.html}. Il déclenche le socle (3 services actifs par présence du jar, T23) :
 * production d'un dossier {@code KO__{ENV}__...} avec {@code ERROR.log}, {@code FAIL.log} et le dump
 * HTML de la step en échec (DOM réel, T19), où la {@code value} du password est blanchie (T20).
 *
 * <p>{@code @Disabled} par défaut (échoue à dessein). Réactiver via
 * {@code -Djunit.jupiter.conditions.deactivate='*DisabledCondition' -Dmaven.test.failure.ignore=true}.
 */
@ExtendWith(SerenityJUnit5Extension.class)
@Disabled("Producteur d'artefacts KO (echec volontaire). Reactiver via "
        + "-Djunit.jupiter.conditions.deactivate='*DisabledCondition'.")
class ArtifactProducerTest {

    @Steps
    FormSteps form;

    @Test
    @DisplayName("T18 - NON PASS - Echec volontaire apres saisie password - produit artefacts KO du socle")
    void T18_fail_after_password() {
        String user = "valeur-visible";
        Secret password = Secret.of("SuperSecretPassword!");
        form.enterCredentials(user, password);

        // sendKeys ne met à jour que la propriété. Forcer aussi la présence du témoin dans
        // le HTML sérialisé avant capture, sinon le test pourrait passer sans aucun masquage.
        Object copied = ((JavascriptExecutor) getDriver()).executeScript("""
                const field = document.getElementById('password');
                field.setAttribute('value', field.value);
                return field.getAttribute('value');
                """);
        org.junit.jupiter.api.Assertions.assertTrue("SuperSecretPassword!".equals(copied),
                "T20 : témoin absent du DOM avant capture");

        // Echec volontaire : element absent => SyncException => test KO => TestFailureManager.
        form.submitWithoutButton();
    }
}

