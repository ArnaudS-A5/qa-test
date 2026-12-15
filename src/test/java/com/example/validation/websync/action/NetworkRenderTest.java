package com.example.validation.websync.action;

import com.example.validation.steps.NetworkRenderSteps;
import net.serenitybdd.annotations.Steps;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SerenityJUnit5Extension.class)
class NetworkRenderTest {
    @Steps
    NetworkRenderSteps saves;

    @Test
    @DisplayName("Deux sauvegardes successives sans répétition du clic")
    void confirmEachSaveWithoutRepeatingTheClick() {
        String firstConfirmation = "ok 1";
        saves.openAndSave(firstConfirmation);

        String secondConfirmation = "ok 2";
        saves.saveAgain(secondConfirmation);
    }
}
