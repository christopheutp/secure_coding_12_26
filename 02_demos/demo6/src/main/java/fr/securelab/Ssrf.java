package fr.securelab;

import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

// Un serveur qui récupère une URL pour un client peut atteindre une destination non autorisée.
// Une liste de destinations exactes, contrôlée avant l'appel HTTP, limite ce pouvoir.
public final class Ssrf {
    public static Resultat executer(boolean corrige, boolean anormal) throws Exception {
        // Deux ressources fictives, sur un port local éphémère. Aucune destination libre.
        HttpServer cible = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        AtomicInteger appels = new AtomicInteger();
        cible.createContext("/public", e -> {
            appels.incrementAndGet();
            repondre(e, "CONTENU_PUBLIC");
        });
        cible.createContext("/interne", e -> {
            appels.incrementAndGet();
            repondre(e, "INFORMATION_INTERNE_FICTIVE");
        });
        cible.start();
        try {
            String base = "http://127.0.0.1:" + cible.getAddress().getPort();
            URI autorisee = URI.create(base + "/public");
            URI demandee = URI.create(base + (anormal ? "/interne" : "/public"));
            Resultat r = corrige ? corrige(demandee, autorisee) : vulnerable(demandee);
            return new Resultat(r.status(), r.entree(), r.sortie(), r.constat() + " Requêtes reçues par le service cible : " + appels.get());
        } finally {
            cible.stop(0);
        }
    }

    public static Resultat vulnerable(URI demandee) throws Exception {
        // L'URL est syntaxiquement valide, mais aucune politique d'autorisation n'est appliquée.
        String contenu = lire(demandee);
        return new Resultat(200, demandee.toString(), contenu, "Le serveur a exécuté la requête HTTP demandée.");
    }

    public static Resultat corrige(URI demandee, URI autorisee) throws Exception {
        // Comparer la destination complète, pas un fragment du nom d'hôte.
        if (!autorisee.equals(demandee)) {
            return new Resultat(403, demandee.toString(), "Destination refusée", "Aucun appel HTTP n'est effectué.");
        }
        return new Resultat(200, demandee.toString(), lire(demandee), "La destination autorisée reste accessible.");
    }

    private static String lire(URI uri) throws Exception {
        // Aucun suivi des redirections, qui pourraient changer la destination après validation.
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).followRedirects(HttpClient.Redirect.NEVER).build()) {
            var requete = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(2)).GET().build();
            return client.send(requete, HttpResponse.BodyHandlers.ofString()).body();
        }
    }

    private static void repondre(com.sun.net.httpserver.HttpExchange e, String texte) throws IOException {
        byte[] bytes = texte.getBytes(StandardCharsets.UTF_8);
        try (e) {
            e.sendResponseHeaders(200, bytes.length);
            e.getResponseBody().write(bytes);
        }
    }
}
