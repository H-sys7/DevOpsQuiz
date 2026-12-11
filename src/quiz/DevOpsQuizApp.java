package quiz;

import java.util.Scanner;

public class DevOpsQuizApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Quiz quiz = new Quiz();
        boolean quitter = false;

        System.out.println("Bienvenue sur DevOpsQuiz !");

        while (!quitter) {
            System.out.println("\n### DEVOPS QUIZ ###");
            System.out.println("1. Commencer un quiz");
            System.out.println("2. Consulter les règles");
            System.out.println("3. Afficher les meilleurs scores");
            System.out.println("4. Quitter");
            System.out.print("Votre choix : ");

            String choix = scanner.nextLine().trim();

            switch (choix) {
                case "1":
                    System.out.print("Entrez votre pseudonyme : ");
                    String pseudo = scanner.nextLine().trim();
                    if (pseudo.isEmpty()) pseudo = "Anonyme";
                    quiz.demarrerQuiz(pseudo);
                    break;
                case "2":
                    System.out.println("\nRÈGLES :");
                    System.out.println("- 10 questions vous seront posées.");
                    System.out.println("- 1 point par bonne réponse.");
                    System.out.println("- Vous pouvez choisir une catégorie.");
                    break;
                case "3":
                    ScoreManager.afficherMeilleursScores();
                    break;
                case "4":
                    System.out.println("Merci d'avoir joué !");
                    quitter = true;
                    break;
                default:
                    System.out.println("Choix invalide, veuillez réessayer."); // F5
            }
        }
        scanner.close();
    }
}
