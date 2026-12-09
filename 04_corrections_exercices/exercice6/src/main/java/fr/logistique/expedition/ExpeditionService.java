package fr.logistique.expedition;

import static fr.logistique.expedition.Modeles.*;
import static fr.logistique.expedition.Erreur.Code.*;

import java.net.URI;
import java.net.http.*;
import java.io.IOException;
import java.time.Duration;
import java.util.*;
import java.util.logging.Logger;

public final class ExpeditionService {
    private final Partenaires partenaires;
    private final Registre registre;
    private final Logger audit;

    public ExpeditionService(Partenaires partenaires, Registre registre, Logger audit) {
        this.partenaires = partenaires;
        this.registre = registre;
        this.audit = audit;
    }

    public Bilan confirmer(Demande demande) {
        String id = UUID.randomUUID().toString();
        audit.info("EXPEDITION_DEBUT id=" + id);
        try {
            verifierDemande(demande);
            List<URI> destinations = new ArrayList<>();
            List<Expedition> lot = new ArrayList<>();
            // Toutes les destinations sont validées avant le premier appel.
            for (var colis : demande.colis()) {
                destinations.add(verifierDestination(colis));
                lot.add(new Expedition(colis.reference(), colis.transporteur(), colis.poidsGrammes()));
            }
            try (HttpClient client = creerClient()) {
                for (int i = 0; i < lot.size(); i++)
                    verifierEligibilite(client, destinations.get(i), lot.get(i).poidsGrammes());
            }
            // Les appels ne sont que des consultations. Aucun effet distant à annuler.
            registre.enregistrer(lot);
            audit.info("EXPEDITION_SUCCES id=" + id + " nombre=" + lot.size());
            return new Bilan(id, List.copyOf(lot));
        } catch (Erreur e) {
            audit.warning("EXPEDITION_ECHEC id=" + id + " code=" + e.code.name());
            throw new Erreur(e.code, id);
        } catch (RuntimeException e) {
            audit.severe("EXPEDITION_ECHEC id=" + id + " code=INTERNE");
            throw new Erreur(INTERNE, id);
        }
    }

    private void verifierDemande(Demande d) {
        if (d == null || d.colis() == null || d.colis().isEmpty() || d.colis().size() > 5 || d.contact() == null || d.contact().length() > 200 || d.token() == null || d.token().length() > 200)
            throw new Erreur(ENTREE);
        Set<String> refs = new HashSet<>();
        for (var c : d.colis()) {
            if (c == null || c.reference() == null || !c.reference().matches("EXP-[0-9]{4}") || !refs.add(c.reference()) || c.poidsGrammes() < 1 || c.poidsGrammes() > 30000 || !Set.of("nord", "sud").contains(c.transporteur() == null ? "" : c.transporteur()) || c.destination() == null || c.destination().length() > 500)
                throw new Erreur(ENTREE);
            if (registre.contient(c.reference())) throw new Erreur(CONFLIT);
        }
    }

    private URI verifierDestination(Colis c) {
        URI demandee;
        try {
            demandee = URI.create(c.destination());
        } catch (IllegalArgumentException e) {
            throw new Erreur(DESTINATION);
        }
        URI autorisee = partenaires.destination(c.transporteur());
        if (!autorisee.equals(demandee)) throw new Erreur(DESTINATION);
        // Utiliser la destination issue de la configuration, non la chaîne externe.
        return autorisee;
    }

    private static HttpClient creerClient() {
        return HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).followRedirects(HttpClient.Redirect.NEVER).build();
    }

    private static void verifierEligibilite(HttpClient client, URI destination, int poids) {
        HttpRequest requete = HttpRequest.newBuilder(destination).timeout(Duration.ofSeconds(1)).header("X-Poids-Grammes", Integer.toString(poids)).GET().build();
        int statut = envoyer(client, requete);
        if (statut == 422) throw new Erreur(REFUS);
        if (statut != 200) throw new Erreur(PARTENAIRE);
    }

    // Le corps de réponse n'est pas nécessaire au contrat d'éligibilité.
    private static int envoyer(HttpClient client, HttpRequest requete) {
        try {
            return client.send(requete, HttpResponse.BodyHandlers.discarding()).statusCode();
        } catch (HttpTimeoutException e) {
            throw new Erreur(DELAI);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Erreur(PARTENAIRE);
        } catch (IOException e) {
            throw new Erreur(PARTENAIRE);
        }
    }
}
