package fr.traitements.taille;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Charger entièrement un fichier trop gros peut épuiser la mémoire.
 * Limiter le nombre d'octets lus permet de refuser le fichier sans
 * en charger tout le contenu.
 */
public class FileSizeDemo {
    private static final int MAX_BYTES = 100;

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("import-", ".txt");
        try {
            for (int size : new int[]{50, 100, 10000}) {
                Files.writeString(file, "A".repeat(size));
                System.out.println("\nFichier reçu : " + size + " octets (limite : " + MAX_BYTES + ")");
                System.out.println("Vulnérable - octets chargés : " + readVulnerable(file).length);
                try {
                    System.out.println("Corrigé - octets chargés : " + readSecure(file).length);
                } catch (IllegalArgumentException e) {
                    System.out.println("Corrigé - " + e.getMessage());
                }
            }
        } finally {
            Files.deleteIfExists(file);
        }
    }

    static byte[] readVulnerable(Path file) throws IOException {
        // La taille du tableau dépend entièrement de la taille du fichier.
        return Files.readAllBytes(file);
    }

    static byte[] readSecure(Path file) throws IOException {
        try (InputStream input = Files.newInputStream(file)) {
            // Un octet supplémentaire suffit pour savoir si la limite est dépassée.
            // Même si le fichier grossit pendant la lecture, on ne le lit pas en entier.
            byte[] data = input.readNBytes(MAX_BYTES + 1);
            if (data.length > MAX_BYTES) {
                throw new IllegalArgumentException("Fichier trop gros : refus après " + data.length + " octets lus.");
            }
            return data;
        }
    }
}
