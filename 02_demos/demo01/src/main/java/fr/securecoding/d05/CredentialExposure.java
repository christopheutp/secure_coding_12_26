
package fr.securecoding.d05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/*
 * Compare deux méthodes de gestion d'un secret :
 * - inscrire sa valeur directement dans le code Java ;
 * - charger sa valeur depuis un fichier externe.
 *
 * L'objectif est de vérifier où le secret reste accessible
 * après compilation et quels risques subsistent.
 */
public final class CredentialExposure {

    public static void main(String[] args) throws IOException {

        // Clé API fictive représentant une information confidentielle.
        String marker = EmbeddedCredential.value();

        // Création d'un fichier de configuration externe temporaire.
        Path directory = Files.createTempDirectory("credential-check-");
        Path config = directory.resolve("credential.txt");

        try {

            // La même clé est utilisée pour comparer les deux approches.
            Files.writeString(config, marker, StandardCharsets.UTF_8);


            // =========================================================
            // 1. SECRET INSCRIT DIRECTEMENT DANS LE CODE
            // =========================================================

            System.out.println("=== 1. SECRET INSCRIT DANS LE CODE ===");

            // EmbeddedCredential contient directement la valeur du secret.
            // Vérifions si la compilation rend cette valeur inaccessible.

            // Un fichier .class contient le bytecode (les instructions
            // exécutées par la JVM) ainsi que les constantes du programme.
            byte[] embedded = classBytes(EmbeddedCredential.class);

            // Recherche de la valeur du secret dans le fichier compilé,
            // sans consulter le code source ni décompiler la classe.
            boolean embeddedFound = contains(embedded, marker);

            System.out.println("Recherche du secret dans EmbeddedCredential.class...");
            System.out.println("Secret retrouvé : " + yesNo(embeddedFound));

            if (embeddedFound) {
                System.out.println("Conclusion : la compilation ne protège pas le secret.");
            }


            // =========================================================
            // 2. SECRET CHARGÉ DEPUIS UN FICHIER EXTERNE
            // =========================================================

            System.out.println("\n=== 2. SECRET EXTERNALISÉ ===");

            // ExternalCredential ne contient pas la valeur du secret.
            // Cette classe connaît uniquement la manière de le récupérer.
            byte[] external = classBytes(ExternalCredential.class);

            // Vérifions que le secret n'apparaît pas dans cette classe compilée.
            boolean externalFound = contains(external, marker);

            System.out.println("Recherche du secret dans ExternalCredential.class...");
            System.out.println("Secret retrouvé : " + yesNo(externalFound));

            // L'application doit néanmoins pouvoir utiliser le secret.
            // Elle le récupère dans le fichier externe pendant son exécution.
            String loadedCredential = ExternalCredential.load(config);

            boolean loaded = loadedCredential.equals(marker);

            System.out.println("Chargement depuis le fichier externe : "
                    + (loaded ? "RÉUSSI" : "ÉCHEC"));

            if (!externalFound && loaded) {
                System.out.println("Conclusion : le secret reste utilisable");
                System.out.println("sans être inscrit dans la classe qui le charge.");
            }


            // =========================================================
            // 3. LIMITES DE L'EXTERNALISATION
            // =========================================================

            System.out.println("\n=== 3. LIMITES DE L'EXTERNALISATION ===");

            // Déplacer le secret dans un fichier externe ne le chiffre pas.
            // Une personne ayant accès à ce fichier peut lire son contenu.
            String configContent = Files.readString(config);

            boolean configFound = configContent.contains(marker);

            System.out.println("Lecture directe du fichier externe...");
            System.out.println("Secret retrouvé : " + yesNo(configFound));

            if (configFound) {
                System.out.println("Conclusion : le fichier externe doit également");
                System.out.println("être protégé contre les accès non autorisés.");
            }


            // =========================================================
            // BILAN
            // =========================================================

            System.out.println("\n=== BILAN ===");
            System.out.println("Compiler un secret ne le protège pas.");
            System.out.println("Externaliser un secret ne le chiffre pas.");
            System.out.println("L'accès à la source du secret doit être contrôlé.");

        } finally {

            // Supprime le fichier contenant le secret et son répertoire,
            // même si une erreur survient pendant l'exécution.
            Files.deleteIfExists(config);
            Files.deleteIfExists(directory);
        }
    }

    static byte[] classBytes(Class<?> type) throws IOException {

        // Ouvre le fichier .class associé à la classe demandée.
        try (var stream = type.getResourceAsStream(
                type.getSimpleName() + ".class")) {

            if (stream == null) {
                throw new IOException("Classe introuvable");
            }

            // Récupère le contenu brut du fichier compilé sous forme d'octets.
            return stream.readAllBytes();
        }
    }

    static boolean contains(byte[] bytes, String text) {

        // Convertit le secret en octets pour le rechercher
        // directement dans le contenu binaire du fichier .class.
        byte[] target = text.getBytes(StandardCharsets.UTF_8);

        // Parcourt le fichier et recherche une suite d'octets
        // correspondant exactement à la valeur du secret.
        for (int i = 0; i <= bytes.length - target.length; i++) {

            if (Arrays.equals(bytes, i, i + target.length,
                    target, 0, target.length)) {

                return true;
            }
        }

        return false;
    }

    private static String yesNo(boolean result) {
        return result ? "OUI" : "NON";
    }
}
