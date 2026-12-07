
package fr.securecoding.d05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/*
 * Chargement d'un secret depuis un fichier externe.
 *
 * La valeur du secret n'est pas inscrite dans cette classe.
 * Elle est récupérée uniquement pendant l'exécution.
 */
final class ExternalCredential {

    private ExternalCredential() {}

    static String load(Path source) throws IOException {

        // Le fichier externe contient la valeur du secret.
        // La classe contient uniquement les instructions pour le lire.

        // strip() retire les espaces et les retours à la ligne
        // présents aux extrémités de la valeur.
        String value = Files.readString(
                source, StandardCharsets.UTF_8).strip();

        // Une configuration vide est refusée pour éviter
        // de poursuivre l'exécution sans secret valide.
        if (value.isBlank()) {
            throw new IOException("Configuration vide");
        }

        // L'externalisation évite d'inscrire le secret dans cette classe,
        // mais ne protège pas automatiquement sa confidentialité.

        // Le fichier externe doit disposer de droits d'accès adaptés
        // pour empêcher sa lecture par des personnes non autorisées.
        return value;
    }
}
