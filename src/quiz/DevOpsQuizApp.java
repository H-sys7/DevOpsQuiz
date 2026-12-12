package quiz;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Point d'entrée de DevOpsQuiz.
 *
 *   java -cp build/classes quiz.DevOpsQuizApp                 -> jeu interactif
 *   java -cp build/classes quiz.DevOpsQuizApp --version       -> affiche la version
 *   java -cp build/classes quiz.DevOpsQuizApp --healthcheck   -> vérification non interactive (pipeline / Docker)
 */
public class DevOpsQuizApp {
    public static final String VERSION = "1.1.0";

    private final Saisie saisie;
    private final ScoreManager scoreManager;
    private final Quiz quiz;

    public DevOpsQuizApp(Saisie saisie, QuestionBank bank, ScoreManager scoreManager) {
        this.saisie = saisie;
        this.scoreManager = scoreManager;
        this.quiz = new Quiz(bank, saisie, scoreManager);
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            switch (args[0]) {
                case "--version":
                    System.out.println(VERSION);
                    return;
                case "--healthcheck":
                    System.exit(verifierFonctionnement(new QuestionBank(), ScoreManager.dossierDonneesParDefaut()));
                    return;
                default:
                    System.err.println("Option inconnue : " + args[0]);
                    System.err.println("Usage : java -cp build/classes quiz.DevOpsQuizApp [--version | --healthcheck]");
                    System.exit(2);
            }
        }

        Path dossier = ScoreManager.dossierDonneesParDefaut();
        AppLogger.initialiser(dossier);
        AppLogger.info("Démarrage de DevOpsQuiz v" + VERSION + " (Java " + System.getProperty("java.version")
                + ", données : " + dossier.toAbsolutePath() + ")");
        new DevOpsQuizApp(new Saisie(System.in), new QuestionBank(), new ScoreManager(dossier)).lancer();
        AppLogger.info("Arrêt de DevOpsQuiz");
    }

    /**
     * Vérification de fonctionnement non interactive : banque de questions complète
     * et dossier de données accessible en écriture. Renvoie 0 si tout va bien, 1 sinon.
     */
    public static int verifierFonctionnement(QuestionBank bank, Path dossierDonnees) {
        int total = bank.getToutesLesQuestions().size();
        if (total < 20) {
            System.out.println("KO - seulement " + total + " questions (20 minimum)");
            return 1;
        }
        for (String categorie : QuestionBank.CATEGORIES) {
            int n = bank.getQuestionsParCategorie(categorie).size();
            if (n < Quiz.NB_QUESTIONS) {
                System.out.println("KO - catégorie " + categorie + " : " + n + " questions (" + Quiz.NB_QUESTIONS + " requises)");
                return 1;
            }
        }
        try {
            Files.createDirectories(dossierDonnees);
        } catch (Exception e) {
            System.out.println("KO - dossier de données inaccessible : " + dossierDonnees.toAbsolutePath());
            return 1;
        }
        if (!Files.isWritable(dossierDonnees)) {
            System.out.println("KO - dossier de données en lecture seule : " + dossierDonnees.toAbsolutePath());
            return 1;
        }
        System.out.println("OK - DevOpsQuiz " + VERSION + " : " + total + " questions, données dans "
                + dossierDonnees.toAbsolutePath());
        return 0;
    }

    /** Boucle du menu principal. Ne s'arrête que sur « 4 » ou si l'entrée standard est fermée. */
    public void lancer() {
        System.out.println("Bienvenue sur DevOpsQuiz v" + VERSION + " !");
        boolean quitter = false;
        try {
            while (!quitter) {
                afficherMenu();
                String choix = saisie.lireLigne();
                try {
                    quitter = traiterChoix(choix);
                } catch (Saisie.EntreeTermineeException e) {
                    throw e;
                } catch (RuntimeException e) {
                    // F5 : une erreur inattendue ne doit pas arrêter brutalement l'application
                    AppLogger.error("Erreur inattendue (choix du menu : " + choix + ")", e);
                    System.out.println("Une erreur inattendue est survenue. Retour au menu.");
                }
            }
        } catch (Saisie.EntreeTermineeException e) {
            System.out.println("\nEntrée standard fermée : arrêt de DevOpsQuiz.");
            AppLogger.warn("Entrée standard fermée : arrêt de l'application"
                    + " (conteneur lancé sans -it ou flux d'entrée terminé ?)");
        }
    }

    private void afficherMenu() {
        System.out.println();
        System.out.println("=============================");
        System.out.println("DEVOPS QUIZ");
        System.out.println("1. Commencer un quiz");
        System.out.println("2. Consulter les règles");
        System.out.println("3. Afficher les meilleurs scores");
        System.out.println("4. Quitter");
        System.out.print("Votre choix : ");
    }

    /** Traite un choix du menu ; renvoie true si l'utilisateur veut quitter. */
    private boolean traiterChoix(String choix) {
        switch (choix) {
            case "1":
                System.out.print("Entrez votre pseudonyme : ");
                String pseudo = ScoreManager.nettoyerPseudo(saisie.lireLigne());
                quiz.jouer(pseudo);
                return false;
            case "2":
                afficherRegles();
                return false;
            case "3":
                scoreManager.afficherMeilleursScores();
                return false;
            case "4":
                System.out.println("Merci d'avoir joué ! À bientôt.");
                return true;
            default:
                System.out.println("Choix invalide : entrez 1, 2, 3 ou 4."); // F5
                AppLogger.warn("Choix de menu invalide : '" + choix + "'");
                return false;
        }
    }

    private void afficherRegles() {
        System.out.println("\n--------------- RÈGLES ---------------");
        System.out.println("- Choisissez une catégorie (Linux, Git, Jenkins, Docker, DevOps) ou le quiz général.");
        System.out.println("- " + Quiz.NB_QUESTIONS + " questions tirées au hasard vous sont posées.");
        System.out.println("- Chaque question a 4 choix (A, B, C, D) et une seule bonne réponse.");
        System.out.println("- 1 point par bonne réponse : note sur 10 et pourcentage en fin de partie.");
        System.out.println("- Votre pseudonyme, votre score et la date sont enregistrés.");
        System.out.println("- Une saisie invalide est simplement redemandée.");
        System.out.println("--------------------------------------");
    }
}
