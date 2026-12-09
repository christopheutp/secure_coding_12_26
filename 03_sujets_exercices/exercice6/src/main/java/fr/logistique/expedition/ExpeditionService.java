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
        // TODO Q4/Q5 — Organiser le traitement et la traçabilité.
        throw new UnsupportedOperationException("Traitement non implémenté");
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
        // TODO Q2 — Appliquer la politique de destination.
        throw new UnsupportedOperationException("Traitement non implémenté");
    }

    private static HttpClient creerClient() {
        // TODO Q3 — Configurer le client HTTP.
        throw new UnsupportedOperationException("Traitement non implémenté");
    }

    private static void verifierEligibilite(HttpClient client, URI destination, int poids) {
        // TODO Q3 — Vérifier l’éligibilité et interpréter la réponse.
        throw new UnsupportedOperationException("Traitement non implémenté");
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
