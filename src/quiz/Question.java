package quiz;

/**
 * Une question à choix multiples : quatre choix (A, B, C, D) et une seule bonne réponse.
 */
public class Question {
    private final String enonce;
    private final String[] choix;
    private final char bonneReponse;
    private final String categorie;

    public Question(String enonce, String[] choix, char bonneReponse, String categorie) {
        if (choix == null || choix.length != 4) {
            throw new IllegalArgumentException("Une question doit avoir exactement 4 choix : " + enonce);
        }
        char lettre = Character.toUpperCase(bonneReponse);
        if (lettre < 'A' || lettre > 'D') {
            throw new IllegalArgumentException("La bonne réponse doit être A, B, C ou D : " + enonce);
        }
        this.enonce = enonce;
        this.choix = choix.clone();
        this.bonneReponse = lettre;
        this.categorie = categorie;
    }

    public String getEnonce() { return enonce; }
    public String[] getChoix() { return choix.clone(); }
    public char getBonneReponse() { return bonneReponse; }
    public String getCategorie() { return categorie; }

    /** Texte du choix correspondant à la bonne réponse. */
    public String getTexteBonneReponse() {
        return choix[bonneReponse - 'A'];
    }

    /** Indique si la saisie du joueur (ex : "b", " B ") correspond à la bonne réponse. */
    public boolean estCorrecte(String saisie) {
        if (!Quiz.estReponseValide(saisie)) {
            return false;
        }
        return Character.toUpperCase(saisie.trim().charAt(0)) == bonneReponse;
    }

    /** Affiche la question et ses quatre choix dans la console. */
    public void afficher(int numero, int total) {
        System.out.println("\nQuestion " + numero + "/" + total + " [" + categorie + "] " + enonce);
        for (int i = 0; i < choix.length; i++) {
            System.out.println("  " + (char) ('A' + i) + ") " + choix[i]);
        }
    }
}
