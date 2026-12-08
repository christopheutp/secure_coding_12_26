package fr.traitements.permissions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Set;

/**
 * Un fichier confidentiel ne doit pas être lisible par tous les comptes
 * du système. Donner les droits de lecture et d'écriture uniquement
 * au propriétaire limite cet accès sur les systèmes de fichiers POSIX.
 */
public class PermissionsDemo {
    public static void main(String[] args) throws IOException {
        Path folder = Files.createTempDirectory("permissions-");
        Path vulnerable = folder.resolve("salaires-vulnerable.txt");
        Path secure = folder.resolve("salaires-secure.txt");
        try {
            // POSIX est le système de droits utilisé notamment sous Linux.
            // Windows utilise généralement un autre système de permissions.
            if (!Files.getFileStore(folder).supportsFileAttributeView("posix")) {
                System.out.println("Ce système de fichiers ne gère pas les droits POSIX.");
                System.out.println("Sous Windows, il faut utiliser les droits d'accès Windows (ACL).");
                return;
            }
            createVulnerable(vulnerable);
            createSecure(secure);
            Files.writeString(vulnerable, "Salaire fictif : 2500 euros");
            Files.writeString(secure, "Salaire fictif : 2500 euros");
            showPermissions("Vulnérable", vulnerable);
            showPermissions("Corrigé", secure);
            System.out.println("Les droits du dossier parent comptent aussi : aucun accès par un autre compte n'est testé ici.");
        } finally {
            Files.deleteIfExists(vulnerable);
            Files.deleteIfExists(secure);
            Files.deleteIfExists(folder);
        }
    }

    static void createVulnerable(Path file) throws IOException {
        // rw- : propriétaire ; r-- : groupe ; r-- : autres comptes.
        Files.createFile(file, PosixFilePermissions.asFileAttribute(
                PosixFilePermissions.fromString("rw-r--r--")));
        // Le réglage du système peut réduire les droits à la création.
        // On impose ici ces droits pour reproduire une configuration trop large.
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-r--r--"));
    }

    static void createSecure(Path file) throws IOException {
        // Aucun droit n'est accordé au groupe ni aux autres comptes.
        Files.createFile(file, PosixFilePermissions.asFileAttribute(
                PosixFilePermissions.fromString("rw-------")));
    }

    static void showPermissions(String label, Path file) throws IOException {
        Set<PosixFilePermission> rights = Files.getPosixFilePermissions(file);
        System.out.println(label + " - droits : " + PosixFilePermissions.toString(rights));
        System.out.println("Lecture autorisée au groupe par les droits du fichier : "
                + (rights.contains(PosixFilePermission.GROUP_READ) ? "oui" : "non"));
        System.out.println("Lecture autorisée aux autres par les droits du fichier : "
                + (rights.contains(PosixFilePermission.OTHERS_READ) ? "oui" : "non"));
    }
}
