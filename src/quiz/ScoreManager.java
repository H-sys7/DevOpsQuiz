package quiz;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Sauvegarde et lecture des scores (F4).
 * Format d'une ligne du fichier : pseudo;score;date  (ex : Hachim;8;11/12/2026 14:05)
 *
 * Le dossier de données est configurable avec la variable d'environnement DEVOPSQUIZ_DATA_DIR
 * (par défaut "data"). Dans Docker il vaut /app/data, monté sur un volume : les scores
 * survivent donc à la suppression du conteneur.
 */
public class ScoreManager {
    public static final String NOM_FICHIER = "scores.txt";
    public static final String VARIABLE_DOSSIER = "DEVOPSQUIZ_DATA_DIR";
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Un score enregistré. */
    public record Score(String pseudo, int points, String date) { }

    private final Path fichierScores;

    public ScoreManager(Path dossierDonnees) {
        this.fichierScores = dossierDonnees.resolve(NOM_FICHIER);
    }

    /** Dossier de données : $DEVOPSQUIZ_DATA_DIR, ou "data" dans le répertoire courant. */
    public static Path dossierDonneesParDefaut() {
        String valeur = System.getenv(VARIABLE_DOSSIER);
        return Paths.get(valeur == null || valeur.isBlank() ? "data" : valeur);
    }

    public Path getFichierScores() {
        return fichierScores;
    }

    /** Retire les caractères qui casseraient le format du fichier et limite la longueur. */
    public static String nettoyerPseudo(String pseudo) {
        String p = pseudo == null ? "" : pseudo.replace(";", ",").replaceAll("\\s+", " ").trim();
        if (p.isEmpty()) {
            p = "Anonyme";
        }
        return p.length() > 20 ? p.substring(0, 20) : p;
    }

    /** Ajoute une ligne pseudo;score;date au fichier des scores (créé si besoin). */
    public void sauvegarderScore(String pseudo, int score) throws IOException {
        Path dossier = fichierScores.toAbsolutePath().getParent();
        if (dossier != null) {
            Files.createDirectories(dossier);
        }
        String ligne = nettoyerPseudo(pseudo) + ";" + score + ";"
                + LocalDateTime.now().format(FORMAT_DATE) + System.lineSeparator();
        Files.writeString(fichierScores, ligne, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /** Analyse une ligne du fichier ; renvoie null si elle est mal formée. */
    public static Score analyserLigne(String ligne) {
        if (ligne == null) {
            return null;
        }
        String[] parts = ligne.split(";");
        if (parts.length != 3) {
            return null;
        }
        try {
            int points = Integer.parseInt(parts[1].trim());
            if (points < 0 || points > Quiz.NB_QUESTIONS) {
                return null;
            }
            return new Score(parts[0].trim(), points, parts[2].trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Lit tous les scores valides ; liste vide si le fichier n'existe pas encore. */
    public List<Score> lireScores() throws IOException {
        List<Score> scores = new ArrayList<>();
        if (!Files.exists(fichierScores)) {
            return scores;
        }
        List<String> lignes = Files.readAllLines(fichierScores, StandardCharsets.UTF_8);
        int numero = 0;
        for (String ligne : lignes) {
            numero++;
            if (ligne.isBlank()) {
                continue;
            }
            Score score = analyserLigne(ligne);
            if (score == null) {
                AppLogger.warn("Ligne " + numero + " de " + fichierScores
                        + " ignorée (format attendu pseudo;score;date) : '" + ligne + "'");
                continue; // ligne corrompue : ignorée
            }
            scores.add(score);
        }
        return scores;
    }

    /** Les {@code nombre} meilleurs scores, du plus élevé au plus faible. */
    public List<Score> meilleursScores(int nombre) throws IOException {
        List<Score> scores = lireScores();
        scores.sort(Comparator.comparingInt(Score::points).reversed());
        return scores.subList(0, Math.min(nombre, scores.size()));
    }

    public void afficherMeilleursScores() {
        System.out.println("\n--------- MEILLEURS SCORES ---------");
        try {
            List<Score> top = meilleursScores(10);
            if (top.isEmpty()) {
                System.out.println("Aucun score enregistré pour le moment.");
            }
            int rang = 1;
            for (Score s : top) {
                System.out.printf("%2d. %-20s %2d/%d   (%s)%n",
                        rang++, s.pseudo(), s.points(), Quiz.NB_QUESTIONS, s.date());
            }
        } catch (IOException e) {
            System.out.println("Impossible de lire les scores : voir les journaux.");
            AppLogger.error("Échec de la lecture de " + fichierScores.toAbsolutePath() + " : " + e, null);
        }
        System.out.println("------------------------------------");
    }
}
