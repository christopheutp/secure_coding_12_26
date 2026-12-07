package fr.securecoding.d07;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/*
 * Demander la suppression d'un fichier ne garantit pas sa suppression.
 * Si le résultat est ignoré, l'application peut annoncer que des données
 * sensibles ont été supprimées alors qu'elles sont toujours accessibles.
 * Lorsqu'on demande à Java de supprimer un fichier, rien ne garantit que la suppression a réussi.
 * Il faut donc vérifier le résultat de l'opération pour éviter de croire que des données confidentielles ont été supprimées alors qu'elles restent accessibles.
 */
public final class FileRemoval {

    static boolean removeUnchecked(Path path) {

        // File.delete() retourne false si la suppression échoue.
        // Ignorer ce retour et renvoyer true annonce un faux succès.
        path.toFile().delete();
        return true;
    }

    static boolean removeChecked(Path path) {

        // Files.delete() lève une IOException si la suppression échoue.
        // Le résultat retourné indique donc si l'opération a réussi.
        try {
            Files.delete(path);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static void main(String[] args) throws IOException {

        // Un répertoire non vide permet de provoquer un échec reproductible.
        Path root = Files.createTempDirectory("file-removal-");
        Path folder = Files.createDirectory(root.resolve("archive"));
        Path file = Files.writeString(
                folder.resolve("record.txt"), "Document fictif");

        try {

            System.out.println("Objectif : supprimer une archive contenant un document.");
            System.out.println("Un répertoire non vide ne peut pas être supprimé directement.");


            // =====================================================
            // 1. MAUVAISE PRATIQUE : RÉSULTAT IGNORÉ
            // =====================================================

            System.out.println("\n=== 1. MAUVAISE PRATIQUE : RÉSULTAT IGNORÉ ===");

            // La méthode annonce un succès sans contrôler le retour de delete().
            boolean unchecked = removeUnchecked(folder);
            boolean fileStillExists = Files.exists(file);

            System.out.println("Suppression annoncée : " + status(unchecked));
            System.out.println("Répertoire toujours présent : " + Files.exists(folder));
            System.out.println("Document toujours présent : " + fileStillExists);

            if (unchecked && fileStillExists) {
                System.out.println("RISQUE : l'application annonce une suppression réussie,");
                System.out.println("mais les données sont toujours accessibles.");
            }


            // =====================================================
            // 2. BONNE PRATIQUE : RÉSULTAT CONTRÔLÉ
            // =====================================================

            System.out.println("\n=== 2. BONNE PRATIQUE : RÉSULTAT CONTRÔLÉ ===");

            // La même suppression échoue, mais cette fois l'échec est signalé.
            boolean checked = removeChecked(folder);

            System.out.println("Suppression annoncée : " + status(checked));
            System.out.println("Répertoire toujours présent : " + Files.exists(folder));

            if (!checked) {
                System.out.println("L'application détecte l'échec et peut le traiter.");
            }


            // =====================================================
            // 3. SUPPRESSION EFFECTIVE
            // =====================================================

            System.out.println("\n=== 3. SUPPRESSION EFFECTIVE ===");

            // Il faut d'abord supprimer le document, puis le répertoire vide.
            boolean fileRemoved = removeChecked(file);
            boolean folderRemoved = fileRemoved && removeChecked(folder);

            System.out.println("Suppression du document : " + status(fileRemoved));
            System.out.println("Suppression du répertoire : " + status(folderRemoved));
            System.out.println("Répertoire toujours présent : " + Files.exists(folder));

            if (folderRemoved && Files.notExists(folder)) {
                System.out.println("La suppression du répertoire a réellement réussi.");
            }

            System.out.println("\nBILAN : vérifier le retour ou l'exception d'une méthode");
            System.out.println("avant d'annoncer le succès d'une opération.");

        } finally {

            // Nettoyage des ressources temporaires, même en cas d'erreur.
            Files.deleteIfExists(file);
            Files.deleteIfExists(folder);
            Files.deleteIfExists(root);
        }
    }

    private static String status(boolean success) {
        return success ? "RÉUSSIE" : "ÉCHEC";
    }
}