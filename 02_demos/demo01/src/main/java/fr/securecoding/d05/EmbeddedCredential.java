
package fr.securecoding.d05;

/*
 * Stockage d'un secret directement dans le code Java.
 *
 * Cette approche expose le secret à toute personne disposant
 * du code source ou du fichier compilé.
 */
final class EmbeddedCredential {

    private EmbeddedCredential() {}

    static String value() {

        // Une clé API est un secret permettant de s'authentifier
        // auprès d'un service informatique.

        // Cette valeur fictive est inscrite directement dans le code.
        // Après compilation, elle reste présente dans le fichier .class
        // et peut être retrouvée sans exécuter le programme.
        return "FAKE-API-KEY-9A7B2C";
    }
}
