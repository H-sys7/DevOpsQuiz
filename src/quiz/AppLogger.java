package quiz;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Journalisation minimale (étape MONITOR).
 * Chaque évènement est écrit :
 *  - sur la sortie d'erreur (récupérée par « docker logs »),
 *  - dans le fichier devopsquiz.log du dossier de données (volume Docker).
 * Format : 2026-12-11 14:05:32 [INFO] message
 */
public final class AppLogger {
    public static final String NOM_FICHIER = "devopsquiz.log";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static Path fichierLog;

    private AppLogger() { }

    /** Active l'écriture dans {dossierDonnees}/devopsquiz.log. */
    public static synchronized void initialiser(Path dossierDonnees) {
        fichierLog = dossierDonnees.resolve(NOM_FICHIER);
    }

    public static String formater(String niveau, String message) {
        return LocalDateTime.now().format(FORMAT) + " [" + niveau + "] " + message;
    }

    public static void info(String message) {
        ecrire("INFO", message, null);
    }

    public static void warn(String message) {
        ecrire("WARN", message, null);
    }

    public static void error(String message, Throwable cause) {
        ecrire("ERROR", message, cause);
    }

    private static synchronized void ecrire(String niveau, String message, Throwable cause) {
        StringBuilder texte = new StringBuilder(formater(niveau, message)).append(System.lineSeparator());
        if (cause != null) {
            StringWriter pile = new StringWriter();
            cause.printStackTrace(new PrintWriter(pile));
            texte.append(pile);
        }
        System.err.print(texte);
        System.err.flush();

        if (fichierLog != null) {
            try {
                Path dossier = fichierLog.toAbsolutePath().getParent();
                if (dossier != null) {
                    Files.createDirectories(dossier);
                }
                Files.writeString(fichierLog, texte, StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e) {
                Path enEchec = fichierLog;
                fichierLog = null; // on n'insiste pas : les logs continuent sur la sortie d'erreur
                System.err.println(formater("WARN", "Fichier journal inaccessible (" + enEchec
                        + ") : " + e.getMessage() + ". Journalisation sur la sortie d'erreur uniquement."));
            }
        }
    }
}
