package com.example.validation.steps;

import com.example.validation.pages.DelayedButtonPage;
import net.serenitybdd.annotations.Step;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Scénarios d'apparition du bouton différé. */
public class DelayedButtonSteps {

    DelayedButtonPage page;

    @Step("Ouvrir la page et programmer l'apparition de #delayed à {0}s")
    public void openAndScheduleDelayedButton(int seconds) {
        page.open();
        page.scheduleDelayedButton(seconds);
    }

    // Même sans @Step, Serenity intercepte les méthodes redéfinissables et peut absorber
    // l'exception attendue. La méthode finale la laisse remonter jusqu'à assertThrows.
    public final void waitForEarlyAppearance() {
        page.waitForEarlyAppearance();
    }

    @Step("Vérifier que le bouton différé apparaît")
    public void checkDelayedButtonAppears() {
        long start = System.nanoTime();
        page.waitForDelayedButton();
        long elapsedMillis = (System.nanoTime() - start) / 1_000_000;

        assertTrue(page.isDelayedButtonVisible(), "Le bouton différé doit être visible");
        System.out.println("[S3] RESULTAT : #delayed trouve en " + elapsedMillis + " ms"
                + " | aucune exception => cas passant confirme");
    }
}
