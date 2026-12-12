package quiz;

/** Question à choix multiples (A, B, C, D). */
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

    public String getTexteBonneReponse() {
        return choix[bonneReponse - 'A'];
    }

    public boolean estCorrecte(String saisie) {
        if (!Quiz.estReponseValide(saisie)) {
            return false;
        }
        return Character.toUpperCase(saisie.trim().charAt(0)) == bonneReponse;
    }

    public void afficher(int numero, int total) {
        System.out.println("\nQuestion " + numero + "/" + total + " [" + categorie + "] " + enonce);
        for (int i = 0; i < choix.length; i++) {
            System.out.println("  " + (char) ('A' + i) + ") " + choix[i]);
        }
    }
}
