package quiz;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Lecture des saisies clavier. Un SEUL Scanner est créé sur System.in pour toute l'application
 * (deux Scanner sur le même flux se « volent » les données et provoquent des plantages).
 */
public class Saisie {

    /** Levée quand l'entrée standard est fermée (Ctrl+D, conteneur lancé sans -it, ...). */
    public static class EntreeTermineeException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public EntreeTermineeException() {
            super("Entrée standard fermée");
        }
    }

    private final Scanner scanner;

    public Saisie(InputStream entree) {
        this.scanner = new Scanner(entree, StandardCharsets.UTF_8);
    }

    /** Lit une ligne sans espaces autour. Lève EntreeTermineeException si plus rien à lire. */
    public String lireLigne() {
        if (!scanner.hasNextLine()) {
            throw new EntreeTermineeException();
        }
        return scanner.nextLine().trim();
    }
}
