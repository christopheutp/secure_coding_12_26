
package fr.securecoding.d06;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/*
 * Lorsqu'on enregistre un objet dans un fichier, ses données
 * confidentielles peuvent être récupérées par un tiers.
 *
 * Pour limiter ce risque, on enregistre uniquement les informations
 * nécessaires, sans modifier ni supprimer celles de l'objet original.
 */
public final class AccountSnapshot {

    // Compte original contenant toutes les informations de l'utilisateur.
    // Le jeton de session est une donnée confidentielle permettant
    // de maintenir l'utilisateur authentifié.
    record FullAccount(String name, String sessionToken)
            implements Serializable {

        // Identifiant de version utilisé pour vérifier la compatibilité
        // de la classe lors de la reconstruction de l'objet.
        @Serial
        private static final long serialVersionUID = 1L;
    }

    // Objet destiné à l'export, contenant uniquement le nom.
    // Le jeton de session n'est pas nécessaire à cet export.
    record PublicAccount(String name) implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;
    }

    public static void main(String[] args) throws IOException {

        // Création d'un compte contenant une information exportable
        // (le nom) et une information confidentielle (le jeton).
        String token = "FAKE-SESSION-TOKEN-4721";
        FullAccount account = new FullAccount("Alice", token);

        System.out.println("=== OBJECTIF ===");
        System.out.println("Enregistrer le nom d'un utilisateur dans un fichier");
        System.out.println("sans exposer son jeton de session.");

        System.out.println("\n=== COMPTE ORIGINAL ===");
        System.out.println("Nom : " + account.name());
        System.out.println("Jeton de session fictif : " + account.sessionToken());

        // Création de deux fichiers temporaires pour comparer
        // l'enregistrement du compte complet et celui du nom uniquement.
        Path folder = Files.createTempDirectory("account-export-");
        Path fullFile = folder.resolve("full-account.ser");
        Path publicFile = folder.resolve("public-account.ser");

        try {

            // =====================================================
            // 1. MAUVAISE PRATIQUE : ENREGISTRER TOUT LE COMPTE
            // =====================================================

            System.out.println("\n=== 1. ENREGISTREMENT DU COMPTE COMPLET ===");

            // La sérialisation transforme un objet en une suite d'octets
            // afin de pouvoir l'enregistrer ou le transmettre.
            // Serializable autorise cette opération en Java.

            // Le compte complet contient le nom et le jeton de session.
            // Sa sérialisation enregistre donc également le jeton.
            byte[] full = serialize(account);

            Files.write(fullFile, full);

            // Simulation d'un tiers ayant récupéré le fichier :
            // recherche des informations dans son contenu,
            // sans reconstruire l'objet Java original.
            boolean fullTokenFound = inspect(fullFile, token);

            if (fullTokenFound) {
                System.out.println("RISQUE : le jeton de session est accessible.");
                System.out.println("Un tiers pourrait l'utiliser pour usurper la session.");
            }


            // =====================================================
            // 2. BONNE PRATIQUE : ENREGISTRER UNIQUEMENT LE NÉCESSAIRE
            // =====================================================

            System.out.println("\n=== 2. ENREGISTREMENT DU NOM UNIQUEMENT ===");

            // Création d'un objet dédié à l'export.
            // On copie uniquement le nom depuis le compte original.
            PublicAccount publicAccount = new PublicAccount(account.name());

            // Ce nouvel objet ne contient aucun jeton de session.
            // Sa sérialisation ne peut donc pas enregistrer cette donnée.
            byte[] minimal = serialize(publicAccount);

            Files.write(publicFile, minimal);

            // Même simulation : un tiers récupère le fichier
            // et tente d'y retrouver le jeton de session.
            boolean publicTokenFound = inspect(publicFile, token);

            if (!publicTokenFound) {
                System.out.println("Le jeton de session est absent du fichier.");
                System.out.println("Seule l'information nécessaire a été exportée.");
            }


            // =====================================================
            // 3. CONSERVATION DES INFORMATIONS ORIGINALES
            // =====================================================

            System.out.println("\n=== 3. VÉRIFICATION DU COMPTE ORIGINAL ===");

            // L'export partiel ne modifie pas le compte original.
            // Toutes ses informations restent disponibles dans l'application.
            System.out.println("Nom toujours disponible : " + account.name());

            System.out.println("Jeton toujours disponible : "
                    + yesNo(account.sessionToken().equals(token)));

            // Dans une application réelle, les informations complètes
            // peuvent rester dans une base de données protégée.
            // Le fichier exporté ne contient qu'une partie de ces informations.


            // =====================================================
            // 4. BILAN DE SÉCURITÉ
            // =====================================================

            System.out.println("\n=== BILAN ===");

            if (fullTokenFound && !publicTokenFound) {

                System.out.println("Compte complet : donnée confidentielle exposée.");
                System.out.println("Export limité : donnée confidentielle absente.");

            } else {
                System.out.println("Résultat inattendu : vérifier les fichiers produits.");
            }

            // La sérialisation n'est pas un chiffrement.
            // Si toutes les informations doivent être sauvegardées,
            // il faut protéger le fichier, notamment par le chiffrement
            // et par des restrictions d'accès.
            System.out.println("La sérialisation ne protège pas la confidentialité.");
            System.out.println("Les fichiers exportés doivent également être protégés.");

        } finally {

            // Suppression des fichiers temporaires,
            // même si une erreur survient pendant l'exécution.
            Files.deleteIfExists(fullFile);
            Files.deleteIfExists(publicFile);
            Files.deleteIfExists(folder);
        }
    }

    static byte[] serialize(Serializable value) throws IOException {

        // Stocke temporairement les données sérialisées en mémoire.
        var buffer = new ByteArrayOutputStream();

        // ObjectOutputStream permet de transformer un objet Java
        // en une représentation binaire.
        try (var out = new ObjectOutputStream(buffer)) {
            out.writeObject(value);
        }

        // Retourne les octets qui pourront être enregistrés dans un fichier.
        return buffer.toByteArray();
    }

    static boolean contains(byte[] bytes, String value) {

        // ISO-8859-1 permet de représenter chaque octet par un caractère.
        // On peut ainsi rechercher les chaînes ASCII connues
        // directement dans les données binaires.
        return new String(bytes, StandardCharsets.ISO_8859_1)
                .contains(value);
    }

    private static boolean inspect(Path file, String token)
            throws IOException {

        // Lecture du contenu brut du fichier sérialisé.
        byte[] bytes = Files.readAllBytes(file);

        // Vérification des informations accessibles dans le fichier.
        boolean nameFound = contains(bytes, "Alice");
        boolean tokenFound = contains(bytes, token);

        System.out.println("Fichier analysé : " + file.getFileName());
        System.out.println("Nom retrouvé : " + yesNo(nameFound));
        System.out.println("Jeton de session retrouvé : " + yesNo(tokenFound));

        // Seule une valeur fictive peut être affichée.
        // Un véritable jeton ne doit jamais apparaître dans les journaux.
        if (tokenFound) {
            System.out.println("Valeur du jeton récupéré : " + token);
        }

        return tokenFound;
    }

    private static String yesNo(boolean result) {
        return result ? "OUI" : "NON";
    }
}
