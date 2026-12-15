package com.example.validation.pages;

import com.example.qa.page.QaPageObject;
import com.example.qa.sync.SyncTimeout;
import net.serenitybdd.annotations.DefaultUrl;
import org.openqa.selenium.By;

/**
 * Page Object dédié à la validation du <b>profil {@link SyncTimeout}</b> passé à {@code WebSync}.
 *
 * <p>Sur une page réelle, un bouton {@code #delayed} est injecté après un délai contrôlé : cela
 * permet d'éprouver le budget d'attente du socle contre un vrai navigateur (pas de fixture locale).
 * Toutes les interactions passent par le {@code WebSync} du socle — champ {@code web} et méthode
 * {@code web(SyncTimeout)} <b>hérités de {@link QaPageObject}</b> (aucun {@code new WebSync(...)} ici).
 */
@DefaultUrl("/")
public class DelayedButtonPage extends QaPageObject {

    private static final By DELAYED = By.id("delayed");

    /** Programme l'apparition du bouton {@code #delayed} après {@code seconds} secondes (JS, page réelle). */
    public void scheduleDelayedButton(int seconds) {
        evaluateJavascript(
                "var ms = arguments[0] * 1000;"
                        + "setTimeout(function () {"
                        + "  var b = document.createElement('button');"
                        + "  b.id = 'delayed'; b.textContent = 'delayed';"
                        + "  document.body.appendChild(b);"
                        + "}, ms);",
                seconds);
    }

    /** Recherche anticipée, limitée à 5 s par défaut. */
    public void waitForEarlyAppearance() {
        web(SyncTimeout.SHORT).waitUntilVisible(DELAYED);
    }

    /** Laisse au bouton le délai normal d'apparition (15 s par défaut). */
    public void waitForDelayedButton() {
        web.waitUntilVisible(DELAYED);
    }

    public boolean isDelayedButtonVisible() {
        return web.isVisible(DELAYED);
    }
}
