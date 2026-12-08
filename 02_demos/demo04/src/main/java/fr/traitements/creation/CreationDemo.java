package fr.traitements.creation;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Enregistrer un nouveau rapport sous un nom déjà utilisé peut effacer
 * le rapport précédent. CREATE_NEW refuse l'écriture si le fichier existe.
 */
public class CreationDemo {
    public static void main(String[] args) throws IOException {
        Path folder = Files.createTempDirectory("rapports-");
        Path vulnerable = folder.resolve("rapport-vulnerable.txt");
        Path secure = folder.resolve("rapport-secure.txt");
        Path newFile = folder.resolve("nouveau.txt");
        try {
            Files.writeString(vulnerable, "Rapport original");
            Files.writeString(secure, "Rapport original");
            System.out.println("Contenu initial des deux fichiers : Rapport original");
            System.out.println("Tentative d'enregistrer : Nouveau rapport");

            writeVulnerable(vulnerable, "Nouveau rapport");
            System.out.println("Vulnérable - contenu restant : " + Files.readString(vulnerable));

            try {
                writeSecure(secure, "Nouveau rapport");
            } catch (FileAlreadyExistsException e) {
                System.out.println("Corrigé - écriture refusée : le fichier existe déjà.");
            }
            System.out.println("Corrigé - contenu conservé : " + Files.readString(secure));
            writeSecure(newFile, "Nouveau rapport");
            System.out.println("Création sous un nom libre : " + Files.readString(newFile));
        } finally {
            Files.deleteIfExists(vulnerable);
            Files.deleteIfExists(secure);
            Files.deleteIfExists(newFile);
            Files.deleteIfExists(folder);
        }
    }

    static void writeVulnerable(Path file, String text) throws IOException {
        // Par défaut, un fichier existant est vidé avant l'écriture.
        Files.writeString(file, text);
    }

    static void writeSecure(Path file, String text) throws IOException {
        // CREATE_NEW vérifie l'absence du fichier au moment de sa création.
        Files.writeString(file, text, StandardOpenOption.CREATE_NEW);
    }
}
