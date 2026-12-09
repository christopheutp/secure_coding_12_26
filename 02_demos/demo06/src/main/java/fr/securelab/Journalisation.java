package fr.securelab;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.logging.*;

// Un journal brut peut révéler un secret ou contenir de fausses lignes issues d'une entrée externe.
// Ne pas enregistrer les secrets, neutraliser les retours à la ligne et tracer les refus.
public final class Journalisation {
    public static Resultat executer(boolean corrige, boolean anormal) throws java.io.UnsupportedEncodingException {
        String identifiant = anormal ? "alice\nINFO AUTH_SUCCESS user=admin" : "alice";
        String token = "TOKEN_FICTIF_42";
        boolean accepte = !anormal;
        var tampon = new ByteArrayOutputStream();
        // Un vrai logger local avec un format texte, sans diffusion vers les journaux du serveur.
        Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.ALL);
        var handler = new StreamHandler(tampon, new Formatter() {
            @Override
            public String format(LogRecord record) {
                return record.getLevel().getName() + " " + record.getMessage() + "\n";
            }
        });
        handler.setEncoding(StandardCharsets.UTF_8.name());
        logger.addHandler(handler);
        try {
            if (corrige) corrige(logger, identifiant, accepte);
            else vulnerable(logger, identifiant, token, accepte);
            handler.flush();
            return new Resultat(200, "Identifiant : " + identifiant + "\nToken : " + token + "\nDécision : " + (accepte ? "accepté" : "refusé"), tampon.toString(StandardCharsets.UTF_8), corrige ? "Le journal ne contient pas le token et conserve un événement par ligne, y compris le refus." : "Le token est enregistré ; une entrée avec un saut de ligne peut créer une fausse ligne et le refus n'est pas tracé explicitement.");
        } finally {
            logger.removeHandler(handler);
            handler.close();
        }
    }

    public static void vulnerable(Logger logger, String identifiant, String token, boolean accepte) {
        // L'entrée non fiable et le secret sont inscrits tels quels dans le journal texte.
        logger.info("AUTH_REQUEST user=" + identifiant + " token=" + token);
        if (accepte) logger.info("AUTH_SUCCESS user=" + identifiant);
    }

    public static void corrige(Logger logger, String identifiant, boolean accepte) {
        // Neutraliser CR et LF pour ce format texte ; le token n'est même pas transmis.
        String utilisateur = identifiant.replace("\r", "\\r").replace("\n", "\\n");
        logger.info("AUTH_REQUEST user=" + utilisateur);
        if (accepte) logger.info("AUTH_SUCCESS user=" + utilisateur);
        else logger.warning("AUTH_DENIED user=" + utilisateur);
    }
}
