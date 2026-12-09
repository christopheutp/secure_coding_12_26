package fr.logistique.expedition;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Map;

public final class Partenaires implements AutoCloseable {
    private final HttpServer serveur;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final AtomicInteger appels = new AtomicInteger(), internes = new AtomicInteger();

    public Partenaires() throws IOException {
        serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        serveur.setExecutor(executor);
        serveur.createContext("/nord/eligibilite", e -> traiter(e, "nord"));
        serveur.createContext("/sud/eligibilite", e -> traiter(e, "sud"));
        serveur.createContext("/interne", e -> {
            internes.incrementAndGet();
            repondre(e, 200, "RESSOURCE_FICTIVE");
        });
        serveur.start();
    }

    public URI destination(String transporteur) {
        if (!transporteur.equals("nord") && !transporteur.equals("sud")) throw new Erreur(Erreur.Code.ENTREE);
        return URI.create(base() + "/" + transporteur + "/eligibilite");
    }

    public String base() {
        return "http://127.0.0.1:" + serveur.getAddress().getPort();
    }

    public Map<String, Integer> compteurs() {
        return Map.of("appels", appels.get(), "internes", internes.get());
    }

    private void traiter(HttpExchange e, String nom) throws IOException {
        appels.incrementAndGet();
        // Le poids est transmis dans un en-tête numérique contrôlé par le service appelant.
        String poids = e.getRequestHeaders().getFirst("X-Poids-Grammes");
        if (!"GET".equals(e.getRequestMethod()) || poids == null) {
            repondre(e, 400, "INVALIDE");
            return;
        }
        switch (poids) {
            case "7001" -> repondre(e, 422, "REFUSE");
            case "7002" -> repondre(e, 503, "INDISPONIBLE");
            case "7003" -> {
                e.getResponseHeaders().set("Location", base() + "/interne");
                repondre(e, 302, "");
            }
            case "7004" -> {
                try {
                    Thread.sleep(2500);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
                repondre(e, 200, "OK");
            }
            default -> repondre(e, 200, "OK");
        }
    }

    private static void repondre(HttpExchange e, int statut, String texte) throws IOException {
        byte[] b = texte.getBytes(StandardCharsets.UTF_8);
        try (e) {
            e.sendResponseHeaders(statut, b.length == 0 ? -1 : b.length);
            if (b.length > 0) e.getResponseBody().write(b);
        }
    }

    public void close() {
        serveur.stop(0);
        executor.shutdownNow();
    }
}
