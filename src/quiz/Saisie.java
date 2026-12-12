package quiz;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Lecture des saisies clavier (un seul Scanner partagé). */
public class Saisie {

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

    public String lireLigne() {
        if (!scanner.hasNextLine()) {
            throw new EntreeTermineeException();
        }
        return scanner.nextLine().trim();
    }
}
