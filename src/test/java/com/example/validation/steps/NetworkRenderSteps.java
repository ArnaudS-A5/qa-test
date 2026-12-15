package com.example.validation.steps;

import com.example.validation.pages.NetworkRenderPage;
import net.serenitybdd.annotations.Step;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NetworkRenderSteps {
    NetworkRenderPage page;

    @Step("Enregistrer une première fois et vérifier la confirmation")
    public void openAndSave(String expectedConfirmation) {
        page.openSavePage();
        saveAndCheckConfirmation(expectedConfirmation);
    }

    @Step("Enregistrer à nouveau et vérifier la confirmation")
    public void saveAgain(String expectedConfirmation) {
        saveAndCheckConfirmation(expectedConfirmation);
    }

    private void saveAndCheckConfirmation(String expectedConfirmation) {
        page.save();
        assertEquals(expectedConfirmation, page.confirmation());
    }
}
