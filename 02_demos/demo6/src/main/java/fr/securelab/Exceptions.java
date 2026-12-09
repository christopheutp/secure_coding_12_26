package fr.securelab;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Une exception ignorée peut faire croire au client qu'une écriture a réussi.
// Ne confirmer le succès qu'après l'écriture et propager l'échec vers la réponse HTTP.
public final class Exceptions {
    public static Resultat executer(boolean corrige, boolean anormal) throws IOException {
        Path dossier = Files.createTempDirectory("ecriture-locale-");
        Path cible = anormal ? dossier.resolve("absent").resolve("donnee.txt") : dossier.resolve("donnee.txt");
        try {
            Resultat resultat;
            try {
                resultat = corrige ? corrige(cible) : vulnerable(cible);
            } catch (IOException e) {
                throw new EcritureImpossible(Files.exists(cible), e);
            }
            return new Resultat(resultat.status(), anormal ? "Écrire dans un dossier absent" : "Écrire dans un dossier existant", resultat.sortie() + "\nFichier réellement créé : " + Files.exists(cible), resultat.constat());
        } finally {
            Files.deleteIfExists(cible);
            Files.deleteIfExists(dossier);
        }
    }

    public static final class EcritureImpossible extends IOException {
        private final boolean fichierCree;

        public EcritureImpossible(boolean fichierCree, IOException cause) {
            super("Écriture impossible", cause);
            this.fichierCree = fichierCree;
        }

        public boolean fichierCree() {
            return fichierCree;
        }
    }

    public static Resultat vulnerable(Path cible) {
        try {
            Files.writeString(cible, "DONNEE_FICTIVE");
        } catch (IOException e) {
            // L'échec est ignoré ; l'exécution continue vers la réponse de succès.
        }
        return new Resultat(200, "", "Écriture réussie", "La réponse de succès est inconditionnelle.");
    }

    public static Resultat corrige(Path cible) throws IOException {
        // L'exception remonte : cette méthode ne peut plus annoncer un faux succès.
        Files.writeString(cible, "DONNEE_FICTIVE");
        return new Resultat(200, "", "Écriture réussie", "Le succès suit une écriture effective.");
    }
}
