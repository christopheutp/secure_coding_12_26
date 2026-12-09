package fr.billetterie;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static fr.billetterie.Modeles.*;

public final class Billetterie {
    private final Depot depot;
    private final Consumer<String> audit;

    public Billetterie(Depot depot, Consumer<String> audit) {
        this.depot = depot;
        this.audit = audit;
    }

    public List<Evenement> rechercher(String terme) {
        if (terme == null || terme.length() > 80) throw Erreur.invalide();
        return depot.transaction(s -> s.rechercher(terme));
    }

    public List<Reservation> reservations(Acteur acteur) {
        return depot.transaction(s -> acteur.est("CLIENT") ? s.reservationsClient(acteur.nom()) : s.reservationsToutes());
    }

    public Reservation consulter(Acteur acteur, String reference) {
        // Q1 — L'autorisation porte sur la ressource et pas seulement sur la connexion.
        try {
            return depot.transaction(s -> {
                Reservation r = s.reservation(reference);
                if (acteur.est("CLIENT") && !r.client().equals(acteur.nom())) throw Erreur.interdit();
                if (!acteur.est("CLIENT") && !acteur.est("AGENT") && !acteur.est("ADMIN")) throw Erreur.interdit();
                return r;
            });
        } catch (Erreur e) {
            tracer(acteur, "CONSULTATION", e.code());
            throw e;
        }
    }

    public Reservation acheter(Acteur acteur, Achat achat) {
        try {
            if (!acteur.est("CLIENT")) throw Erreur.interdit();
            if (achat == null || achat.reference() == null || !achat.reference().matches("[A-Z0-9-]{3,24}") || achat.evenementId() == null || !achat.evenementId().matches("EV-[0-9]{3}") || achat.quantite() == null || achat.quantite() < 1 || achat.quantite() > 4 || achat.courriel() == null || achat.courriel().length() > 120 || !achat.courriel().matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}") || (achat.note() != null && achat.note().length() > 200))
                throw Erreur.invalide();
            Reservation resultat = depot.transaction(s -> {
                Evenement e = s.evenement(achat.evenementId());
                if (!e.publie()) throw Erreur.absent();
                // Q3 — Le tarif du catalogue est la source de vérité ; le total transmis n'est pas utilisé.
                int total = Math.multiplyExact(e.prixCentimes(), achat.quantite());
                Reservation r = new Reservation(achat.reference(), acteur.nom(), e.id(), achat.quantite(), total, achat.courriel(), "CONFIRMEE", null, null);
                // Q5 — Tout échec remonte à la frontière transactionnelle, qui annule le retrait de places.
                s.retirerPlaces(e.id(), achat.quantite());
                s.inserer(r);
                return r;
            });
            tracer(acteur, "ACHAT", "SUCCES");
            return resultat;
        } catch (Erreur e) {
            tracer(acteur, "ACHAT", e.code());
            throw e;
        } catch (RuntimeException e) {
            tracer(acteur, "ACHAT", "ECHEC_TECHNIQUE");
            throw e;
        }
    }

    public Reservation demanderRemboursement(Acteur acteur, String reference, Decision decision) {
        try {
            verifierAgent(acteur, decision);
            Reservation resultat = depot.transaction(s -> {
                Reservation r = s.reservation(reference);
                if (!r.statut().equals("CONFIRMEE")) throw Erreur.conflit("ETAT_INCOMPATIBLE");
                s.modifierRemboursement(reference, "EN_ATTENTE", acteur.nom(), null);
                return s.reservation(reference);
            });
            tracer(acteur, "REMBOURSEMENT_DEMANDE", "SUCCES");
            return resultat;
        } catch (Erreur e) {
            tracer(acteur, "REMBOURSEMENT_DEMANDE", e.code());
            throw e;
        } catch (RuntimeException e) {
            tracer(acteur, "REMBOURSEMENT_DEMANDE", "ECHEC_TECHNIQUE");
            throw e;
        }
    }

    public Reservation approuverRemboursement(Acteur acteur, String reference, Decision decision) {
        try {
            verifierAgent(acteur, decision);
            Reservation resultat = depot.transaction(s -> {
                Reservation r = s.reservation(reference);
                if (!r.statut().equals("EN_ATTENTE")) throw Erreur.conflit("ETAT_INCOMPATIBLE");
                // Q4 — Le demandeur ne peut pas valider sa propre décision.
                if (acteur.nom().equals(r.demandeurRemboursement())) throw Erreur.interdit();
                s.modifierRemboursement(reference, "REMBOURSEE", r.demandeurRemboursement(), acteur.nom());
                s.restituerPlaces(r.evenementId(), r.quantite());
                return s.reservation(reference);
            });
            tracer(acteur, "REMBOURSEMENT_VALIDATION", "SUCCES");
            return resultat;
        } catch (Erreur e) {
            tracer(acteur, "REMBOURSEMENT_VALIDATION", e.code());
            throw e;
        } catch (RuntimeException e) {
            tracer(acteur, "REMBOURSEMENT_VALIDATION", "ECHEC_TECHNIQUE");
            throw e;
        }
    }

    private void verifierAgent(Acteur acteur, Decision decision) {
        if (!acteur.est("AGENT")) throw Erreur.interdit();
        if (decision == null || decision.motif() == null || decision.motif().isBlank() || decision.motif().length() > 200)
            throw Erreur.invalide();
    }

    // Q6 — Les champs sont issus de l'identité authentifiée et de constantes serveur.
    private void tracer(Acteur acteur, String action, String resultat) {
        audit.accept("id=" + UUID.randomUUID() + " acteur=" + acteur.nom() + " action=" + action + " resultat=" + resultat);
    }
}
