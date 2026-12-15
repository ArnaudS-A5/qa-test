package com.example.validation.reporting;

import java.nio.file.Path;

import com.example.qa.data.DataFileManager;
import com.example.qa.data.DataFiles;
import com.example.qa.secret.Secret;
import com.example.validation.steps.FormSteps;
import net.serenitybdd.annotations.Steps;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Les données restent inspectables ici. */
@ExtendWith(SerenityJUnit5Extension.class)
class FormReportTest {
    private final DataFileManager data = DataFiles.csv(Path.of("src/test/resources/FormReportTest.csv"), ';');

    @Steps
    FormSteps formSteps;

    @Test
    @DisplayName("Envoi du formulaire avec confirmation")
    void submitForm() {
        String user = data.getValue(0, "utilisateur");
        Secret password = Secret.of("temoin-rapport-confidentiel");
        formSteps.enterCredentials(user, password);

        String option = data.getValue(0, "option");
        formSteps.submit(option);
        formSteps.checkConfirmation();
    }
}
