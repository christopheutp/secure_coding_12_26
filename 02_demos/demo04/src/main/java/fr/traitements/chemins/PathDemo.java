package fr.traitements.chemins;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Un utilisateur autorisé à lire les documents publics ne doit pas
 * pouvoir lire les salaires. Vérifier le véritable emplacement du
 * fichier avant de le lire empêche de sortir du dossier autorisé.
 */
public class PathDemo {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("documents-");
        Path allowed = Files.createDirectory(root.resolve("public"));
        Path publicFile = allowed.resolve("notice.txt");
        Path secretFile = root.resolve("salaires.txt");
        Path link = allowed.resolve("raccourci.txt");
        try {
            Files.writeString(publicFile, "Horaires : 9h - 17h");
            Files.writeString(secretFile, "Salaire fictif : 2500 euros");
            System.out.println("Dossier autorisé : " + allowed);
            System.out.println("Fichier interdit : " + secretFile);

            List<String> names = new ArrayList<>(List.of("notice.txt", "../salaires.txt"));
            // Un lien symbolique ressemble à un fichier du dossier public,
            // mais renvoie ici vers le fichier des salaires.
            try {
                Files.createSymbolicLink(link, secretFile);
                names.add("raccourci.txt");
            } catch (IOException | UnsupportedOperationException | SecurityException e) {
                System.out.println("Lien symbolique non disponible sur ce poste : " + e.getMessage());
            }

            for (String name : names) {
                System.out.println("\nFichier demandé : " + name);
                System.out.println("Vulnérable : " + readVulnerable(allowed, name));
                try {
                    System.out.println("Corrigé : " + readSecure(allowed, name));
                } catch (IllegalArgumentException e) {
                    System.out.println("Corrigé : " + e.getMessage());
                }
            }
        } finally {
            Files.deleteIfExists(link);
            Files.deleteIfExists(publicFile);
            Files.deleteIfExists(secretFile);
            Files.deleteIfExists(allowed);
            Files.deleteIfExists(root);
        }
    }

    static String readVulnerable(Path allowed, String name) throws IOException {
        // resolve() assemble le dossier et le nom ; il ne vérifie pas
        // que le fichier final appartient réellement au dossier public.
        return Files.readString(allowed.resolve(name));
    }

    static String readSecure(Path allowed, String name) throws IOException {
        // toRealPath() retrouve le véritable emplacement du fichier existant :
        // il élimine les .. et suit les liens symboliques.
        Path file = allowed.resolve(name).toRealPath();
        if (!file.startsWith(allowed.toRealPath())) {
            throw new IllegalArgumentException("Accès refusé : fichier hors du dossier public.");
        }
        // Le dossier doit rester sous le contrôle de l’application entre le contrôle et la lecture.
        return Files.readString(file);
    }
}
