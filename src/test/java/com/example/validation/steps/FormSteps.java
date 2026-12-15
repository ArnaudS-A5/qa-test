package com.example.validation.steps;

import com.example.qa.secret.Secret;
import com.example.validation.pages.FormPage;
import net.serenitybdd.annotations.Step;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FormSteps {
    FormPage page;

    @Step("Renseigner les identifiants")
    public void enterCredentials(String user, Secret password) {
        page.openForm();
        page.enterUser(user);
        page.enterPassword(password);
    }

    @Step("Choisir une option et envoyer le formulaire")
    public void submit(String option) {
        page.choose(option);
        page.accept();
        page.send();
    }

    @Step("Vérifier la confirmation de l’envoi")
    public void checkConfirmation() {
        assertEquals("submitted", page.confirmation());
    }

    @Step("Tenter l’envoi sans bouton de validation")
    public void submitWithoutButton(Secret password) {
        assertTrue(page.prepareMaskingWitness(password), "T20 : témoin absent du DOM avant capture");
        page.accept();
        page.clickMissingButton();
    }
}
