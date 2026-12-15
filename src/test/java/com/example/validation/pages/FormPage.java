package com.example.validation.pages;

import com.example.qa.page.QaPageObject;
import com.example.qa.secret.Secret;
import com.example.qa.sync.SyncTimeout;
import com.example.validation.support.Fixtures;
import org.openqa.selenium.By;

/** Interactions avec le formulaire autonome partagé par les scénarios de rapport et de masquage. */
public class FormPage extends QaPageObject {
    private static final By USER = By.id("text");
    private static final By PASSWORD = By.id("password");
    private static final By CHOICE = By.id("select");
    private static final By ACCEPT = By.id("checkbox");
    private static final By SEND = By.id("submit");
    private static final By CONFIRMATION = By.id("submitted");
    private static final By MISSING = By.id("bouton-inexistant");

    public void openForm() {
        getDriver().get(Fixtures.url("form.html"));
    }

    public void enterUser(String user) {
        web.type(USER, user);
    }

    public void enterPassword(Secret password) {
        web.type(PASSWORD, password);
    }

    public void choose(String option) {
        web.selectByValue(CHOICE, option);
    }

    public void accept() {
        web.click(ACCEPT);
    }

    public void send() {
        web.click(SEND);
    }

    public String confirmation() {
        return web.getText(CONFIRMATION);
    }

    /**
     * La saisie ne modifie que la propriété. Pour T20, recopier sa valeur dans l'attribut
     * sérialisé et vérifier le témoin avant la capture, sans exposer le secret à l'assertion.
     */
    public boolean prepareMaskingWitness(Secret expected) {
        Object copied = evaluateJavascript("""
                const field = document.getElementById('password');
                field.setAttribute('value', field.value);
                return field.getAttribute('value');
                """);
        return copied instanceof String value && expected.sha256Prefix().equals(Secret.of(value).sha256Prefix());
    }

    /** Cible absente à dessein dans le producteur T18. */
    public void clickMissingButton() {
        web(SyncTimeout.LONG).click(MISSING);
    }
}
