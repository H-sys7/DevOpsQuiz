package quiz;

public class Question {
    private String enonce;
    private String[] choix;
    private char bonneReponse;
    private String categorie;

    public Question(String enonce, String[] choix, char bonneReponse, String categorie) {
        this.enonce = enonce;
        this.choix = choix;
        this.bonneReponse = bonneReponse;
        this.categorie = categorie;
    }

    public String getEnonce() { return enonce; }
    public String[] getChoix() { return choix; }
    public char getBonneReponse() { return bonneReponse; }
    public String getCategorie() { return categorie; }

    // Méthode pour afficher la question joliment dans la console
    public void afficher() {
        System.out.println("\n[" + categorie + "] " + enonce);
        System.out.println("A) " + choix[0]);
        System.out.println("B) " + choix[1]);
        System.out.println("C) " + choix[2]);
        System.out.println("D) " + choix[3]);
    }
}
