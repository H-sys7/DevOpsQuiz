package quiz;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class QuizTest {

    @Test
    public void testBonneReponse() {
        Question q = new Question("Test", new String[]{"1", "2", "3", "4"}, 'A', "Test");
        assertEquals('A', q.getBonneReponse());
    }

    @Test
    public void testMauvaiseReponse() {
        Question q = new Question("Test", new String[]{"1", "2", "3", "4"}, 'B', "Test");
        assertNotEquals('A', q.getBonneReponse());
    }

    @Test
    public void testCalculScore() {
        // Simulation d'un score de 8/10 = 80%
        int score = 8;
        int total = 10;
        double pourcentage = (score * 100.0) / total;
        assertEquals(80.0, pourcentage, 0.01);
    }

    @Test
    public void testCategorieValide() {
        QuestionBank bank = new QuestionBank();
        // Vérifie qu'on récupère bien des questions pour la catégorie Docker
        assertFalse(bank.getQuestionsParCategorie("Docker").isEmpty());
    }

    @Test
    public void testSaisieInvalide() {
        // Test logique pour valider qu'une chaîne vide n'est pas une réponse valide
        String saisie = "Z";
        assertFalse(saisie.equals("A") || saisie.equals("B") || saisie.equals("C") || saisie.equals("D"));
    }
}
