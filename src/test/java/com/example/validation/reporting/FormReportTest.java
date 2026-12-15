package com.example.validation.reporting;

import java.nio.file.Path;

import com.example.qa.data.DataRow;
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
    private final DataRow jdd = DataFiles
            .csv(Path.of("src/test/resources/FormReportTest.csv"), ';')
            .currentRow();

    @Steps
    FormSteps formSteps;

    @Test
    @DisplayName("Envoi du formulaire avec confirmation")
    void submitForm() {
        String user = jdd.getValue("utilisateur");
        Secret password = Secret.of("temoin-rapport-confidentiel");
        formSteps.enterCredentials(user, password);

        String option = jdd.getValue("option");
        formSteps.submit(option);
        formSteps.checkConfirmation();
    }
}
