package fr.traitements.flux;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Une erreur pendant la lecture peut empêcher la fermeture d'un fichier.
 * Le try-with-resources garantit que Java appelle close(), même si
 * le traitement du contenu déclenche une exception.
 */
public class FileResourceDemo {
    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("prix-", ".txt");
        try {
            for (String text : new String[]{"120", "prix-inconnu"}) {
                Files.writeString(file, text);
                System.out.println("\nContenu du fichier : " + text);
                FileInputStream vulnerable = new FileInputStream(file.toFile());
                try {
                    try {
                        System.out.println("Vulnérable - prix lu : " + readVulnerable(vulnerable));
                    } catch (NumberFormatException e) {
                        System.out.println("Vulnérable - le prix n'est pas un nombre.");
                    }
                    System.out.println("Fichier encore ouvert : " + (vulnerable.getChannel().isOpen() ? "oui" : "non"));
                } finally {
                    // Nettoyage après l'observation, pour ne pas laisser le fichier ouvert.
                    vulnerable.close();
                }

                FileInputStream secure = new FileInputStream(file.toFile());
                try {
                    System.out.println("Corrigé - prix lu : " + readSecure(secure));
                } catch (NumberFormatException e) {
                    System.out.println("Corrigé - le prix n'est pas un nombre.");
                }
                System.out.println("Fichier encore ouvert : " + (secure.getChannel().isOpen() ? "oui" : "non"));
            }
        } finally {
            Files.deleteIfExists(file);
        }
    }

    static int readVulnerable(FileInputStream input) throws IOException {
        int price = Integer.parseInt(new String(input.readAllBytes(), StandardCharsets.UTF_8));
        // Si parseInt() échoue, cette fermeture n'est jamais exécutée.
        input.close();
        return price;
    }

    static int readSecure(FileInputStream input) throws IOException {
        // Java ferme automatiquement input à la sortie du bloc try,
        // y compris si parseInt() déclenche une exception.
        try (input) {
            return Integer.parseInt(new String(input.readAllBytes(), StandardCharsets.UTF_8));
        }
    }
}
