package quiz;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ScoreManagerTest {

    @TempDir
    Path dossier;

    @Test
    @DisplayName("Sauvegarde : pseudo, score et date sont écrits puis relus")
    void testSauvegardeEtLecture() throws Exception {
        ScoreManager manager = new ScoreManager(dossier.resolve("data"));
        manager.sauvegarderScore("Alice", 7);
        manager.sauvegarderScore("Bob", 9);

        List<ScoreManager.Score> scores = manager.lireScores();
        assertEquals(2, scores.size());
        assertEquals("Alice", scores.get(0).pseudo());
        assertEquals(7, scores.get(0).points());
        assertTrue(scores.get(0).date().matches("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}"));
    }

    @Test
    @DisplayName("Meilleurs scores triés du plus haut au plus bas")
    void testMeilleursScoresTries() throws Exception {
        ScoreManager manager = new ScoreManager(dossier);
        manager.sauvegarderScore("A", 3);
        manager.sauvegarderScore("B", 10);
        manager.sauvegarderScore("C", 6);
        List<ScoreManager.Score> top = manager.meilleursScores(2);
        assertEquals(2, top.size());
        assertEquals("B", top.get(0).pseudo());
        assertEquals("C", top.get(1).pseudo());
    }

    @Test
    @DisplayName("Une ligne corrompue dans le fichier est ignorée sans planter")
    void testLigneCorrompueIgnoree() throws Exception {
        ScoreManager manager = new ScoreManager(dossier);
        manager.sauvegarderScore("Alice", 5);
        Files.writeString(manager.getFichierScores(), "ligne_corrompue\nBob;abc;01/01/2026 10:00\n",
                StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        assertEquals(1, manager.lireScores().size());
    }

    @Test
    @DisplayName("Le pseudo est nettoyé pour ne pas casser le format du fichier")
    void testNettoyerPseudo() {
        assertEquals("Anonyme", ScoreManager.nettoyerPseudo("   "));
        assertEquals("a,b", ScoreManager.nettoyerPseudo("a;b"));
        assertEquals(20, ScoreManager.nettoyerPseudo("x".repeat(50)).length());
    }

    @Test
    @DisplayName("Vérification de fonctionnement non interactive (utilisée par le pipeline)")
    void testVerificationFonctionnement() {
        assertEquals(0, DevOpsQuizApp.verifierFonctionnement(new QuestionBank(), dossier.resolve("data")));
    }
}
