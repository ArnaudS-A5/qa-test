package com.example.validation.config.defaults;

import com.example.qa.page.QaPageObject;
import com.example.qa.sync.SyncException;
import com.example.qa.sync.SyncTimeout;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import com.example.validation.support.Fixtures;
import com.example.validation.support.Timeouts;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;

import java.time.Duration;

import static com.example.validation.support.ProfileBounds.since;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Groupe {@code defaults} — vue de profil du PageObject : {@code QaPageObject.web(SyncTimeout)} renvoie une
 * vue <b>distincte</b>, et l'utiliser ne modifie pas {@code web} (profil MEDIUM). Profils aux défauts du
 * socle : SHORT 5 s (marge 2 s), MEDIUM 15 s (marge 5 s). Fixture {@code states.html}.
 */
@ExtendWith(SerenityJUnit5Extension.class)
class ProfileViewDefaultTest {

    /** Sonde technique. Les vues restent privées, même pour la mesure de leur isolation. */
    static final class ProbePage extends QaPageObject {
        private static final By ABSENT = By.id("absent");

        void openFixture() {
            getDriver().get(Fixtures.url("states.html"));
        }

        boolean hasIndependentViews() {
            var shortView = web(SyncTimeout.SHORT);
            return shortView != web && shortView != web(SyncTimeout.SHORT);
        }

        void clickWithShortWait() {
            web(SyncTimeout.SHORT).click(ABSENT);
        }

        void clickWithDefaultWait() {
            web.click(ABSENT);
        }
    }

    // ---- T77 : vue de profil distincte, sans effet sur web ----
    @Test
    @DisplayName("T77 - NON PASS - web(SHORT) : vue distincte qui expire a 5s ; web reste MEDIUM et expire a 15s ensuite")
    void T77_web_isolated() {
        ProbePage page = new ProbePage();
        page.openFixture();
        Duration shortTimeout = Timeouts.defaultOf(SyncTimeout.SHORT);
        Duration mediumTimeout = Timeouts.defaultOf(SyncTimeout.MEDIUM);
        assertTrue(page.hasIndependentViews(), "T77 : chaque vue SHORT doit être neuve et distincte de web");

        long start = System.nanoTime();
        SyncException exShort = assertThrows(SyncException.class, page::clickWithShortWait, "T77 : vue SHORT sur absent");
        long msShort = since(start);
        assertTrue(exShort.getMessage().contains("[ABSENT]"), "T77 : code [ABSENT] attendu, message=" + exShort.getMessage());
        assertTrue(msShort >= shortTimeout.toMillis() && msShort < shortTimeout.plus(Timeouts.SHORT_MARGIN).toMillis(),
                "T77 : la vue doit expirer au profil SHORT (" + shortTimeout.toMillis() + " ms), ms=" + msShort);

        start = System.nanoTime();
        SyncException exDefault = assertThrows(SyncException.class, page::clickWithDefaultWait,
                "T77 : web sur absent, apres usage de la vue");
        long msDefault = since(start);
        assertTrue(exDefault.getMessage().contains("[ABSENT]"), "T77 : code [ABSENT] attendu, message=" + exDefault.getMessage());
        assertTrue(msDefault >= mediumTimeout.toMillis() && msDefault < mediumTimeout.plus(Timeouts.MARGIN).toMillis(),
                "T77 : web doit rester au profil MEDIUM (" + mediumTimeout.toMillis() + " ms) apres usage de la vue, ms=" + msDefault);

        System.out.println("[T77] RESULTAT : exception attendue=SyncException [ABSENT] via web(SHORT) | levee=OUI | type reel="
                + exShort.getClass().getName() + " | en " + msShort + " ms (SHORT " + shortTimeout.toMillis() + ") | message=\""
                + exShort.getMessage() + "\" => cas non passant confirme");
        System.out.println("[T77] RESULTAT : exception attendue=SyncException [ABSENT] via web apres la vue | levee=OUI | type reel="
                + exDefault.getClass().getName() + " | en " + msDefault + " ms (MEDIUM " + mediumTimeout.toMillis()
                + ", inchange) | message=\"" + exDefault.getMessage() + "\" => cas non passant confirme");
    }
}
