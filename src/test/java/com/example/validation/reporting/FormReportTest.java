package com.example.validation.reporting;

import com.example.qa.secret.Secret;
import com.example.validation.steps.FormSteps;
import net.serenitybdd.annotations.Steps;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Les données restent inspectables ici. La CI relit la hiérarchie du rapport Serenity. */
@ExtendWith(SerenityJUnit5Extension.class)
class FormReportTest {
    @Steps
    FormSteps form;

    @Test
    @DisplayName("Envoi du formulaire avec confirmation")
    void submitForm() {
        String user = "utilisateur-fictif";
        Secret password = Secret.of("temoin-rapport-confidentiel");
        form.enterCredentials(user, password);

        String option = "b";
        form.submit(option);
        form.checkConfirmation();
    }
}
