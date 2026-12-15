package com.example.validation.site;

import com.example.qa.sync.SyncException;
import com.example.validation.steps.DelayedButtonSteps;
import net.serenitybdd.annotations.Steps;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertThrows;

/** Le bouton apparaît à mi-chemin entre les deux délais par défaut de la page (5 et 15 s). */
@ExtendWith(SerenityJUnit5Extension.class)
class DynamicWaitTest {

    @Steps
    DelayedButtonSteps delayed;

    @Test
    @DisplayName("S3 - NON PASS - Le bouton prevu a 10s est absent apres 5s")
    void S3_short() {
        int delaySeconds = 10;
        delayed.openAndScheduleDelayedButton(delaySeconds);

        SyncException failure = assertThrows(SyncException.class, delayed::waitForEarlyAppearance,
                "L'attente doit expirer avant l'apparition du bouton");
        System.out.println("[S3] RESULTAT : exception attendue=SyncException"
                + " | levee=OUI | type reel=" + failure.getClass().getName()
                + " | message=\"" + String.valueOf(failure.getMessage()).lines().findFirst().orElse("")
                + "\" => cas non passant confirme");
    }

    @Test
    @DisplayName("S3 - PASS - Le bouton prevu a 10s apparait avant 15s")
    void S3_medium() {
        int delaySeconds = 10;
        delayed.openAndScheduleDelayedButton(delaySeconds);
        delayed.checkDelayedButtonAppears();
    }
}
