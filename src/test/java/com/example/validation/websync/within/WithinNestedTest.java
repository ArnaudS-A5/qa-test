package com.example.validation.websync.within;

import com.example.qa.sync.SyncException;
import com.example.qa.sync.SyncTimeout;
import com.example.qa.sync.WebSync;
import net.serenitybdd.annotations.Steps;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import com.example.validation.steps.websync.ReadSteps;
import com.example.validation.steps.websync.WithinSteps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Surface {@code WebSync} — vues {@code within} imbriquées : sur 2 niveaux, container ou child absent, la cause
 * nomme l'élément absent (T11, fixture {@code websync/within/nested.html}) ; sur <b>5 niveaux</b>
 * (T79 à T81, fixture {@code websync/within/nested-deep.html}). Cas passants et constats en étapes ; les appels dont
 * on attend l'échec restent directs ({@code assertThrows}).
 *
 * <p>La fixture à 5 niveaux contient deux branches de même structure et, dans la branche B, un <b>leurre</b> placé avant
 * le vrai chemin : seule une chaîne qui respecte chacun des 5 conteneurs atteint « cible B ». Chaque niveau est
 * ré-résolu à chaque appel (aucun handle conservé).
 */
@ExtendWith(SerenityJUnit5Extension.class)
class WithinNestedTest {

    private static final String NESTED_FIXTURE = "websync/within/nested.html";
    private static final By BOX = By.id("box");
    private static final By CHILD = By.id("child");
    private static final By MISSING_BOX = By.id("box-bidon");
    private static final By MISSING_CHILD = By.id("child-bidon");

    private static final String FIXTURE = "websync/within/nested-deep.html";
    private static final By BRANCH_B = By.id("branche-b");
    private static final By LEVEL_2 = By.className("niveau-2");
    private static final By LEVEL_3 = By.className("niveau-3");
    private static final By LEVEL_4 = By.className("niveau-4");
    private static final By LEVEL_5 = By.className("niveau-5");
    private static final By LEVEL_3_ABSENT = By.className("niveau-3-absent");
    private static final By TARGET = By.className("cible");
    private static final By ACTION = By.className("action");
    private static final By STATUS = By.id("statut");

    /** Les 5 conteneurs du vrai chemin, du plus externe au plus interne. */
    private static final List<By> PATH_B = List.of(BRANCH_B, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5);

    @Steps
    WithinSteps within;

    @Steps
    ReadSteps read;

    // ---- T11 : within sur 2 niveaux, container vs child (fixture websync/within/nested.html) ----
    @Test
    @DisplayName("T11 - PASS + NON PASS - within : clic reussi, sinon la cause nomme l'element absent")
    void T11_within() {
        within.open(NESTED_FIXTURE);

        // Cas nominal : within(#box).click(#child) reussit.
        within.click(List.of(BOX), CHILD);

        // Cas non passants : appels directs (une etape avalerait l'exception), chacun precede de son constat.
        WebSync web = new WebSync(SyncTimeout.SHORT);

        // Container bidon : le maillon fautif est le container (within ne resout rien avant l'action).
        assertEquals(0, read.count(MISSING_BOX), "T11 : constat, #box-bidon est absent");
        WebSync missingBox = web.within(MISSING_BOX);
        SyncException exContainer = assertThrows(SyncException.class, () -> missingBox.click(CHILD));
        assertTrue(exContainer.getMessage().contains("[ABSENT]"), "T11 : [ABSENT] sur container");
        assertTrue(exContainer.getCause() instanceof NoSuchElementException,
                "T11 : cause NoSuchElementException attendue, recue=" + exContainer.getCause());
        assertTrue(exContainer.getCause().getMessage().contains("box-bidon"),
                "T11 : la cause doit nommer le container absent (box-bidon), cause=" + exContainer.getCause().getMessage());
        System.out.println("[T11] RESULTAT (container bidon) : exception attendue=SyncException [ABSENT] sur le container"
                + " | levee=OUI | type reel=" + exContainer.getClass().getName() + " | cause designe box-bidon"
                + " | message=\"" + exContainer.getMessage() + "\"");

        // Child bidon : le maillon fautif est le child.
        assertEquals(0, read.countWithin(BOX, MISSING_CHILD), "T11 : constat, #child-bidon est absent de #box");
        WebSync box = web.within(BOX);
        SyncException exChild = assertThrows(SyncException.class, () -> box.click(MISSING_CHILD));
        assertTrue(exChild.getMessage().contains("[ABSENT]"), "T11 : [ABSENT] sur child");
        assertTrue(exChild.getCause() instanceof NoSuchElementException,
                "T11 : cause NoSuchElementException attendue, recue=" + exChild.getCause());
        assertTrue(exChild.getCause().getMessage().contains("child-bidon"),
                "T11 : la cause doit nommer le child absent (child-bidon), cause=" + exChild.getCause().getMessage());
        System.out.println("[T11] RESULTAT (child bidon) : exception attendue=SyncException [ABSENT] sur le child"
                + " | levee=OUI | type reel=" + exChild.getClass().getName() + " | cause designe child-bidon"
                + " | message=\"" + exChild.getMessage() + "\" => cas non passant confirme");
    }

    // ---- T79 : lecture de l'element le plus encapsule, a travers 5 within ----
    @Test
    @DisplayName("T79 - PASS - within x5 : lit 'cible B' au 5e niveau, la ou la racine et une chaine courte voient d'autres cibles")
    void T79_within_read() {
        within.open(FIXTURE);

        String target = within.getText(PATH_B, TARGET);
        assertEquals("cible B", target, "T79 : la chaine des 5 within doit atteindre la cible de la branche B");
        assertEquals(1, within.count(PATH_B, TARGET), "T79 : une seule cible dans le 5e niveau");
        List<String> root = read.getTexts(TARGET);
        assertEquals(List.of("cible A", "leurre B", "cible B"), root, "T79 : a la racine, les trois cibles de la page");
        String shortChain = within.getText(List.of(BRANCH_B, LEVEL_2), TARGET);
        assertEquals("leurre B", shortChain, "T79 : sans le niveau 3, la premiere cible trouvee est le leurre");

        System.out.println("[T79] RESULTAT : 5 within => \"" + target + "\" | racine=" + root + " | 2 within => \""
                + shortChain + "\" | aucune exception => cas passant confirme");
    }

    // ---- T80 : action sur l'element le plus encapsule, a travers 5 within ----
    @Test
    @DisplayName("T80 - PASS - within x5 : le clic atteint le bouton du 5e niveau de la branche B, pas le leurre")
    void T80_within_click() {
        within.open(FIXTURE);

        within.click(PATH_B, ACTION);
        String status = read.getText(STATUS);
        assertEquals("B", status, "T80 : le clic doit declencher le bouton de la cible B (ni A, ni le leurre)");

        System.out.println("[T80] RESULTAT : clic a travers 5 within => statut=" + status
                + " | aucune exception => cas passant confirme");
    }

    // ---- T81 : un maillon absent au milieu de la chaine ----
    @Test
    @DisplayName("T81 - NON PASS - within x5 avec le niveau 3 absent : SyncException [ABSENT], la cause designe le maillon manquant")
    void T81_within_missing() {
        within.open(FIXTURE);
        WebSync brokenChain = new WebSync(SyncTimeout.SHORT)
                .within(BRANCH_B).within(LEVEL_2).within(LEVEL_3_ABSENT).within(LEVEL_4).within(LEVEL_5);

        SyncException ex = assertThrows(SyncException.class, () -> brokenChain.click(ACTION),
                "T81 : un maillon absent doit faire echouer l'action au timeout");
        assertTrue(ex.getMessage().contains("[ABSENT]"), "T81 : code [ABSENT] attendu, message=" + ex.getMessage());
        assertTrue(ex.getCause() instanceof NoSuchElementException, "T81 : cause NoSuchElementException attendue, recue=" + ex.getCause());
        assertTrue(ex.getCause().getMessage().contains("niveau-3-absent"),
                "T81 : la cause doit designer le maillon manquant (niveau-3-absent), cause=" + ex.getCause().getMessage());
        assertEquals("aucune", read.getText(STATUS), "T81 : aucun bouton ne doit avoir ete clique");

        System.out.println("[T81] RESULTAT : exception attendue=SyncException [ABSENT] | levee=OUI | type reel="
                + ex.getClass().getName() + " | cause designe niveau-3-absent | message=\"" + ex.getMessage()
                + "\" => cas non passant confirme");
    }
}
