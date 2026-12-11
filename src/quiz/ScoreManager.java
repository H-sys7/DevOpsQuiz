package quiz;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ScoreManager {
    private static final String FICHIER_SCORES = "scores.txt";

    public static void sauvegarderScore(String pseudo, int score) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FICHIER_SCORES, true))) {
            String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            writer.write(pseudo + ";" + score + ";" + date);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde du score : " + e.getMessage());
        }
    }

    public static void afficherMeilleursScores() {
        System.out.println("\n--- MEILLEURS SCORES ---");
        List<String> scores = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(FICHIER_SCORES))) {
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                scores.add(ligne);
            }
        } catch (FileNotFoundException e) {
            System.out.println("Aucun score enregistré pour le moment.");
            return;
        } catch (IOException e) {
            System.err.println("Erreur de lecture : " + e.getMessage());
            return;
        }

        // Affichage simple (on pourrait trier par score décroissant)
        for (String s : scores) {
            String[] parts = s.split(";");
            if (parts.length == 3) {
                System.out.println("Joueur : " + parts[0] + " | Score : " + parts[1] + "/10 | Date : " + parts[2]);
            }
        }
        System.out.println("------------------------\n");
    }
}
