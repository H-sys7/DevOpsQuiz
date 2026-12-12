package quiz;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class QuizTest {

    private final Question question =
            new Question("Quelle commande construit une image ?",
                    new String[]{"docker run", "docker build", "docker pull", "docker ps"}, 'B', "Docker");

    // ---------- Les 5 tests demandés par le sujet ----------

    @Test
    @DisplayName("Bonne réponse : la saisie correcte est acceptée (majuscule, minuscule, espaces)")
    void testBonneReponse() {
        assertTrue(question.estCorrecte("B"));
        assertTrue(question.estCorrecte("b"));
        assertTrue(question.estCorrecte("  B "));
    }

    @Test
    @DisplayName("Mauvaise réponse : une autre lettre est refusée")
    void testMauvaiseReponse() {
        assertFalse(question.estCorrecte("A"));
        assertFalse(question.estCorrecte("C"));
        assertFalse(question.estCorrecte("D"));
    }

    @Test
    @DisplayName("Calcul du score : 1 point par bonne réponse, note sur 10 et pourcentage")
    void testCalculScore() {
        List<Question> questions = List.of(question, question, question, question);
        List<String> reponses = List.of("B", "A", "b", "D"); // 2 bonnes réponses sur 4
        int score = Quiz.calculerScore(questions, reponses);
        assertEquals(2, score);
        assertEquals(50.0, Quiz.calculerPourcentage(score, 4), 0.001);
        assertEquals(80.0, Quiz.calculerPourcentage(8, 10), 0.001);
        assertEquals(8.0, Quiz.calculerNoteSur10(8, 10), 0.001);
        assertEquals(0.0, Quiz.calculerPourcentage(0, 0), 0.001);
    }

    @Test
    @DisplayName("Catégorie valide : nom ou numéro reconnus, 10 questions de la bonne catégorie")
    void testCategorieValide() {
        assertEquals("Docker", QuestionBank.resoudreCategorie("docker"));
        assertEquals("Linux", QuestionBank.resoudreCategorie("1"));
        assertEquals(QuestionBank.GENERAL, QuestionBank.resoudreCategorie("6"));
        assertEquals(QuestionBank.GENERAL, QuestionBank.resoudreCategorie("general"));

        List<Question> tirage = new QuestionBank().tirerQuestions("Docker", Quiz.NB_QUESTIONS);
        assertEquals(Quiz.NB_QUESTIONS, tirage.size());
        assertTrue(tirage.stream().allMatch(q -> q.getCategorie().equals("Docker")));
    }

    @Test
    @DisplayName("Saisie invalide : tout ce qui n'est pas A, B, C ou D est refusé")
    void testSaisieInvalide() {
        assertFalse(Quiz.estReponseValide("Z"));
        assertFalse(Quiz.estReponseValide(""));
        assertFalse(Quiz.estReponseValide("AB"));
        assertFalse(Quiz.estReponseValide("1"));
        assertFalse(Quiz.estReponseValide(null));
        assertTrue(Quiz.estReponseValide("c"));
        assertNull(QuestionBank.resoudreCategorie("Cuisine"));
        assertNull(QuestionBank.resoudreCategorie("9"));
    }

    // ---------- Tests complémentaires ----------

    @Test
    @DisplayName("Banque : au moins 20 questions, 4 choix chacune, 10 par catégorie")
    void testBanqueDeQuestions() {
        QuestionBank bank = new QuestionBank();
        assertTrue(bank.getToutesLesQuestions().size() >= 20);
        for (Question q : bank.getToutesLesQuestions()) {
            assertEquals(4, q.getChoix().length, q.getEnonce());
            assertTrue("ABCD".indexOf(q.getBonneReponse()) >= 0, q.getEnonce());
        }
        for (String categorie : QuestionBank.CATEGORIES) {
            assertTrue(bank.getQuestionsParCategorie(categorie).size() >= Quiz.NB_QUESTIONS, categorie);
        }
        assertEquals(Quiz.NB_QUESTIONS, bank.tirerQuestions(QuestionBank.GENERAL, Quiz.NB_QUESTIONS).size());
    }

    @Test
    @DisplayName("Une question mal construite est refusée")
    void testQuestionInvalide() {
        assertThrows(IllegalArgumentException.class,
                () -> new Question("?", new String[]{"a", "b", "c"}, 'A', "Linux"));
        assertThrows(IllegalArgumentException.class,
                () -> new Question("?", new String[]{"a", "b", "c", "d"}, 'E', "Linux"));
    }

    @Test
    @DisplayName("v1.1.0 : récapitulatif des questions ratées avec la bonne réponse")
    void testRecapitulatifErreurs() {
        assertEquals("Aucune erreur : bravo !", Quiz.construireRecapitulatif(List.of()));
        String recap = Quiz.construireRecapitulatif(List.of(question));
        assertTrue(recap.contains("Questions à revoir (1)"));
        assertTrue(recap.contains("B) docker build"));
    }

    @Test
    @DisplayName("v1.1.0 : format des lignes de journal")
    void testFormatLog() {
        String ligne = AppLogger.formater("INFO", "Démarrage");
        assertTrue(ligne.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2} \\[INFO\\] Démarrage"), ligne);
    }

    @Test
    @DisplayName("Message de fin adapté au pourcentage")
    void testMessageFin() {
        assertEquals("Excellent travail !", Quiz.messageFin(80));
        assertEquals("Pas mal, continuez comme ça !", Quiz.messageFin(50));
        assertTrue(Quiz.messageFin(20).startsWith("Il faut"));
    }
}
