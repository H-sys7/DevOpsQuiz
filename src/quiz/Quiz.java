package quiz;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Déroulement d'une partie : choix de la catégorie (F2), 10 questions,
 * calcul et affichage du résultat (F3), sauvegarde du score (F4).
 */
public class Quiz {
    public static final int NB_QUESTIONS = 10;

    private final QuestionBank bank;
    private final Saisie saisie;
    private final ScoreManager scoreManager;

    public Quiz(QuestionBank bank, Saisie saisie, ScoreManager scoreManager) {
        this.bank = bank;
        this.saisie = saisie;
        this.scoreManager = scoreManager;
    }

    // ------------------------------------------------------------------
    // Logique métier (sans entrée/sortie) : c'est elle que testent les tests JUnit
    // ------------------------------------------------------------------

    /** Une réponse est valide si c'est exactement une lettre A, B, C ou D (majuscule ou minuscule). */
    public static boolean estReponseValide(String saisie) {
        if (saisie == null) {
            return false;
        }
        String s = saisie.trim().toUpperCase();
        return s.length() == 1 && "ABCD".indexOf(s.charAt(0)) >= 0;
    }

    /** Nombre de bonnes réponses : un point par bonne réponse. */
    public static int calculerScore(List<Question> questions, List<String> reponses) {
        int score = 0;
        for (int i = 0; i < questions.size() && i < reponses.size(); i++) {
            if (questions.get(i).estCorrecte(reponses.get(i))) {
                score++;
            }
        }
        return score;
    }

    /** Pourcentage de réussite (0 si aucune question). */
    public static double calculerPourcentage(int score, int total) {
        if (total <= 0) {
            return 0.0;
        }
        return score * 100.0 / total;
    }

    /** Note ramenée sur 10. */
    public static double calculerNoteSur10(int score, int total) {
        return calculerPourcentage(score, total) / 10.0;
    }

    /** Message de fin adapté au résultat. */
    public static String messageFin(double pourcentage) {
        if (pourcentage == 100) return "Parfait ! Vous maîtrisez le sujet.";
        if (pourcentage >= 80) return "Excellent travail !";
        if (pourcentage >= 50) return "Pas mal, continuez comme ça !";
        return "Il faut encore réviser... Courage !";
    }

    // ------------------------------------------------------------------
    // Partie interactive
    // ------------------------------------------------------------------

    /** Demande une catégorie jusqu'à obtenir une saisie valide (F5). */
    public String choisirCategorie() {
        while (true) {
            System.out.println("\nChoisissez une catégorie :");
            for (int i = 0; i < QuestionBank.CATEGORIES.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + QuestionBank.CATEGORIES.get(i));
            }
            System.out.println("  " + (QuestionBank.CATEGORIES.size() + 1) + ". Quiz général (toutes catégories)");
            System.out.print("Votre choix : ");
            String categorie = QuestionBank.resoudreCategorie(saisie.lireLigne());
            if (categorie != null) {
                return categorie;
            }
            System.out.println("Catégorie invalide : entrez un numéro entre 1 et "
                    + (QuestionBank.CATEGORIES.size() + 1) + " ou le nom d'une catégorie.");
        }
    }

    /** Lit une réponse A/B/C/D en redemandant tant que la saisie est invalide (F5). */
    private String lireReponse() {
        System.out.print("Votre réponse (A, B, C ou D) : ");
        String reponse = saisie.lireLigne();
        while (!estReponseValide(reponse)) {
            System.out.print("Saisie invalide. Entrez A, B, C ou D : ");
            reponse = saisie.lireLigne();
        }
        return reponse.toUpperCase();
    }

    /** Joue une partie complète et renvoie le score obtenu. */
    public int jouer(String pseudo) {
        String categorie = choisirCategorie();
        List<Question> questions = bank.tirerQuestions(categorie, NB_QUESTIONS);
        int total = questions.size();
        int score = 0;
        List<Question> erreurs = new ArrayList<>();

        AppLogger.info("Début de partie : joueur=" + pseudo + ", catégorie=" + categorie);
        System.out.println("\nC'est parti " + pseudo + " ! Catégorie : " + categorie + " (" + total + " questions)");
        for (int i = 0; i < total; i++) {
            Question q = questions.get(i);
            q.afficher(i + 1, total);
            String reponse = lireReponse();
            if (q.estCorrecte(reponse)) {
                System.out.println("Correct !");
                score++;
            } else {
                System.out.println("Faux. La bonne réponse était : "
                        + q.getBonneReponse() + ") " + q.getTexteBonneReponse());
                erreurs.add(q);
            }
        }

        afficherResultat(score, total);
        afficherRecapitulatif(erreurs);
        AppLogger.info(String.format("Fin de partie : joueur=%s, catégorie=%s, score=%d/%d (%.0f %%)",
                pseudo, categorie, score, total, calculerPourcentage(score, total)));

        try {
            scoreManager.sauvegarderScore(pseudo, score);
            System.out.println("Score enregistré.");
        } catch (IOException e) {
            System.out.println("Impossible d'enregistrer le score : voir les journaux.");
            AppLogger.error("Échec de la sauvegarde du score de " + pseudo + " dans "
                    + scoreManager.getFichierScores().toAbsolutePath() + " : " + e, null);
        }
        return score;
    }

    /** v1.1.0 : liste des questions ratées avec leur bonne réponse, pour réviser. */
    public static String construireRecapitulatif(List<Question> erreurs) {
        if (erreurs.isEmpty()) {
            return "Aucune erreur : bravo !";
        }
        StringBuilder sb = new StringBuilder("Questions à revoir (" + erreurs.size() + ") :");
        for (Question q : erreurs) {
            sb.append(System.lineSeparator())
              .append("  - [").append(q.getCategorie()).append("] ").append(q.getEnonce())
              .append(System.lineSeparator())
              .append("    -> ").append(q.getBonneReponse()).append(") ").append(q.getTexteBonneReponse());
        }
        return sb.toString();
    }

    private void afficherRecapitulatif(List<Question> erreurs) {
        System.out.println(construireRecapitulatif(erreurs));
        System.out.println("=====================================");
    }

    private void afficherResultat(int score, int total) {
        double pourcentage = calculerPourcentage(score, total);
        System.out.println("\n============ FIN DU QUIZ ============");
        System.out.println("Bonnes réponses : " + score + "/" + total);
        System.out.printf("Note : %.1f/10%n", calculerNoteSur10(score, total));
        System.out.printf("Pourcentage : %.0f %%%n", pourcentage);
        System.out.println(messageFin(pourcentage));
        System.out.println("=====================================");
    }
}
