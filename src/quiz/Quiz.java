package quiz;

import java.util.List;
import java.util.Scanner;

public class Quiz {
    private QuestionBank bank;
    private Scanner scanner;

    public Quiz() {
        this.bank = new QuestionBank();
        this.scanner = new Scanner(System.in);
    }

    public void demarrerQuiz(String pseudo) {
        System.out.println("\nChoisissez une catégorie (Linux, Git, Jenkins, Docker, DevOps) ou tapez 'Général' :");
        String categorie = scanner.nextLine().trim();

        List<Question> questions = bank.getQuestionsParCategorie(categorie);
        
        if (questions.isEmpty()) {
            System.out.println("Catégorie invalide. Lancement d'un quiz général.");
            questions = bank.getQuestionsParCategorie("Général");
        }

        int score = 0;
        int total = questions.size();

        for (int i = 0; i < total; i++) {
            Question q = questions.get(i);
            q.afficher();

            System.out.print("Votre réponse (A, B, C ou D) : ");
            String reponse = scanner.nextLine().trim().toUpperCase();

            // Gestion des saisies incorrectes (F5)
            while (!reponse.equals("A") && !reponse.equals("B") && !reponse.equals("C") && !reponse.equals("D")) {
                System.out.print("Saisie invalide. Entrez A, B, C ou D : ");
                reponse = scanner.nextLine().trim().toUpperCase();
            }

            if (reponse.charAt(0) == q.getBonneReponse()) {
                System.out.println("Correct !");
                score++;
            } else {
                System.out.println("Faux. La bonne réponse était : " + q.getBonneReponse());
            }
        }

        // Affichage du score final (F3)
        double pourcentage = (score * 100.0) / total;
        System.out.println("\n=== FIN DU QUIZ ===");
        System.out.println("Note : " + score + "/" + total);
        System.out.printf("Pourcentage : %.2f%%\n", pourcentage);
        
        if (pourcentage >= 80) System.out.println("Excellent travail !");
        else if (pourcentage >= 50) System.out.println("Pas mal, continuez !");
        else System.out.println("Il faut réviser...");

        // Sauvegarde (F4)
        ScoreManager.sauvegarderScore(pseudo, score);
    }
}
