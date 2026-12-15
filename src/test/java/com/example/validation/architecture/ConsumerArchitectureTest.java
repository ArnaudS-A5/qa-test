package com.example.validation.architecture;

import com.example.qa.page.QaPageObject;
import com.example.qa.sync.SyncTimeout;
import com.example.qa.sync.WebSync;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** Contrôle les parcours consommateurs, y compris les Steps appelés par les scénarios négatifs. */
class ConsumerArchitectureTest {
    @Test
    void onlyPagesHandleWebSynchronization() {
        var consumer = new ClassFileImporter().importPackages("com.example.validation");
        classes().that().resideInAPackage("..pages..")
                .should().beAssignableTo(QaPageObject.class)
                .check(consumer);

        // Le parcours de sauvegarde repose sur les pages, même dans le lot technique websync.
        noClasses().that().resideOutsideOfPackages("..pages..", "..config..", "..websync..",
                        "..architecture..", "..support..", "..demo..")
                .or().haveSimpleName("NetworkRenderTest")
                .should().dependOnClassesThat()
                .haveFullyQualifiedName(WebSync.class.getName())
                .orShould().dependOnClassesThat().haveFullyQualifiedName(SyncTimeout.class.getName())
                .orShould().dependOnClassesThat().resideInAnyPackage("org.openqa.selenium..")
                .because("les tests et Steps métier confient sélecteurs, pilote et délais aux pages")
                .check(consumer);
    }
}
