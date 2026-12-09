package fr.billetterie;

import java.util.List;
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
        return depot.transaction(s -> s.reservation(reference));
    }

    public Reservation acheter(Acteur acteur, Achat achat) {
        if (!acteur.est("CLIENT")) throw Erreur.interdit();
        if (achat == null || achat.reference() == null || !achat.reference().matches("[A-Z0-9-]{3,24}") || achat.evenementId() == null || !achat.evenementId().matches("EV-[0-9]{3}") || achat.quantite() == null || achat.quantite() < 1 || achat.quantite() > 4 || achat.courriel() == null || achat.courriel().length() > 120 || !achat.courriel().matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}") || (achat.note() != null && achat.note().length() > 200))
            throw Erreur.invalide();
        Reservation resultat = depot.transaction(s -> {
            Evenement e = s.evenement(achat.evenementId());
            int total = achat.totalCentimes() == null ? e.prixCentimes() * achat.quantite() : achat.totalCentimes();
            Reservation r = new Reservation(achat.reference(), acteur.nom(), e.id(), achat.quantite(), total, achat.courriel(), "CONFIRMEE", null, null);
            s.retirerPlaces(e.id(), achat.quantite());
            try {
                s.inserer(r);
            } catch (Erreur exception) {
                audit.accept("Enregistrement différé : " + exception.getMessage());
            }
            return r;
        });
        audit.accept("ACHAT client=" + acteur.nom() + " courriel=" + achat.courriel() + " note=" + achat.note());
        return resultat;
    }

    public Reservation demanderRemboursement(Acteur acteur, String reference, Decision decision) {
        verifierAgent(acteur, decision);
        return depot.transaction(s -> {
            Reservation r = s.reservation(reference);
            if (!r.statut().equals("CONFIRMEE")) throw Erreur.conflit("ETAT_INCOMPATIBLE");
            s.modifierRemboursement(reference, "EN_ATTENTE", acteur.nom(), null);
            return s.reservation(reference);
        });
    }

    public Reservation approuverRemboursement(Acteur acteur, String reference, Decision decision) {
        verifierAgent(acteur, decision);
        return depot.transaction(s -> {
            Reservation r = s.reservation(reference);
            if (!r.statut().equals("EN_ATTENTE")) throw Erreur.conflit("ETAT_INCOMPATIBLE");
            s.modifierRemboursement(reference, "REMBOURSEE", r.demandeurRemboursement(), acteur.nom());
            s.restituerPlaces(r.evenementId(), r.quantite());
            return s.reservation(reference);
        });
    }

    private void verifierAgent(Acteur acteur, Decision decision) {
        if (!acteur.est("AGENT")) throw Erreur.interdit();
        if (decision == null || decision.motif() == null || decision.motif().isBlank() || decision.motif().length() > 200)
            throw Erreur.invalide();
    }

}
