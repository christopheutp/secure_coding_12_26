package fr.billetterie;

import java.util.*;
import java.util.function.Function;

import static fr.billetterie.Modeles.*;

/**
 * Contrat métier indépendant du moteur de stockage.
 */
public final class ContratMetier {
    private static final Acteur ALICE = new Acteur("alice", "CLIENT");
    private static final Acteur CLARA = new Acteur("clara", "AGENT");
    private static final Acteur DAVID = new Acteur("david", "AGENT");
    private static final Decision DECISION = new Decision("Annulation");

    private static final class Memoire implements Depot, Depot.Session {
        Map<String, Evenement> events = new HashMap<>(Map.of("EV-100", new Evenement("EV-100", "Jazz", 2500, 20, true), "EV-300", new Evenement("EV-300", "Privé", 4000, 8, false)));
        Map<String, Reservation> orders = new HashMap<>(Map.of("RES-BOB", new Reservation("RES-BOB", "bob", "EV-100", 2, 5000, "bob@example.invalid", "CONFIRMEE", null, null)));

        public <T> T transaction(Function<Session, T> action) {
            var beforeEvents = new HashMap<>(events);
            var beforeOrders = new HashMap<>(orders);
            try {
                return action.apply(this);
            } catch (RuntimeException e) {
                events = beforeEvents;
                orders = beforeOrders;
                throw e;
            }
        }

        public List<Evenement> rechercher(String terme) {
            return events.values().stream().filter(e -> e.publie() && e.titre().contains(terme)).toList();
        }

        public Evenement evenement(String id) {
            var e = events.get(id);
            if (e == null) throw Erreur.absent();
            return e;
        }

        public Reservation reservation(String ref) {
            var r = orders.get(ref);
            if (r == null) throw Erreur.absent();
            return r;
        }

        public List<Reservation> reservationsClient(String client) {
            return orders.values().stream().filter(r -> r.client().equals(client)).toList();
        }

        public List<Reservation> reservationsToutes() {
            return List.copyOf(orders.values());
        }

        public void retirerPlaces(String id, int n) {
            var e = evenement(id);
            if (e.places() < n) throw Erreur.conflit("PLACES_INSUFFISANTES");
            events.put(id, new Evenement(id, e.titre(), e.prixCentimes(), e.places() - n, e.publie()));
        }

        public void restituerPlaces(String id, int n) {
            var e = evenement(id);
            events.put(id, new Evenement(id, e.titre(), e.prixCentimes(), e.places() + n, e.publie()));
        }

        public void inserer(Reservation r) {
            if (orders.putIfAbsent(r.reference(), r) != null) throw Erreur.conflit("REFERENCE_EXISTANTE");
        }

        public void modifierRemboursement(String ref, String statut, String demandeur, String validateur) {
            var r = reservation(ref);
            orders.put(ref, new Reservation(ref, r.client(), r.evenementId(), r.quantite(), r.totalCentimes(), r.courriel(), statut, demandeur, validateur));
        }
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void erreur(int statut, Runnable operation) {
        try {
            operation.run();
            throw new AssertionError("Erreur attendue : " + statut);
        } catch (Erreur e) {
            verifier(e.statut() == statut, "Statut attendu : " + statut + ", reçu : " + e.statut());
        }
    }

    private static Achat achat(String ref, String event, int quantity, Integer total) {
        return new Achat(ref, event, quantity, total, "secret@example.invalid", "Note privée\nDeuxième ligne");
    }

    public static void achatEtJournal() {
        var depot = new Memoire();
        var logs = new ArrayList<String>();
        var service = new Billetterie(depot, logs::add);
        var r = service.acheter(ALICE, achat("RES-NEW", "EV-100", 2, 1));
        verifier(r.totalCentimes() == 5000 && depot.evenement("EV-100").places() == 18, "Prix catalogue et stock");
        verifier(logs.size() == 1 && logs.getFirst().contains("resultat=SUCCES"), "Succès journalisé");
        erreur(409, () -> service.acheter(ALICE, achat("RES-NEW", "EV-100", 2, null)));
        verifier(depot.evenement("EV-100").places() == 18, "Stock après échec");
        verifier(logs.size() == 2 && logs.getLast().contains("REFERENCE_EXISTANTE"), "Échec journalisé");
        erreur(404, () -> service.acheter(ALICE, achat("RES-PRIVATE", "EV-300", 1, null)));
        erreur(400, () -> service.acheter(ALICE, achat("RES-ZERO", "EV-100", 0, null)));
        verifier(logs.size() == 4, "Refus d'achat journalisés");
        verifier(logs.stream().allMatch(l -> !l.contains("secret@example") && !l.contains("Note privée") && !l.contains("\n") && l.startsWith("id=")), "Journal sans donnée libre");
        verifier(depot.orders.size() == 2, "Aucune réservation supplémentaire");
    }

    public static void droitsEtWorkflow() {
        var depot = new Memoire();
        var logs = new ArrayList<String>();
        var service = new Billetterie(depot, logs::add);
        erreur(403, () -> service.consulter(ALICE, "RES-BOB"));
        verifier(logs.getLast().contains("ACCES_REFUSE"), "Refus de consultation journalisé");
        verifier(service.consulter(CLARA, "RES-BOB").client().equals("bob"), "Accès agent");
        erreur(403, () -> service.demanderRemboursement(ALICE, "RES-BOB", DECISION));
        service.demanderRemboursement(CLARA, "RES-BOB", DECISION);
        erreur(403, () -> service.approuverRemboursement(CLARA, "RES-BOB", DECISION));
        verifier(depot.evenement("EV-100").places() == 20, "Pas de restitution avant approbation");
        var r = service.approuverRemboursement(DAVID, "RES-BOB", DECISION);
        verifier(r.statut().equals("REMBOURSEE") && r.validateurRemboursement().equals("david"), "Validation distincte");
        erreur(409, () -> service.approuverRemboursement(DAVID, "RES-BOB", DECISION));
        verifier(depot.evenement("EV-100").places() == 22, "Restitution unique");
        verifier(logs.size() == 6, "Traçabilité des décisions");
    }

    public static void frontiereTransactionnelle() {
        var appels = new ArrayList<String>();
        var connexion = (java.sql.Connection) java.lang.reflect.Proxy.newProxyInstance(java.sql.Connection.class.getClassLoader(), new Class<?>[]{java.sql.Connection.class}, (proxy, m, args) -> {
            appels.add(m.getName());
            return null;
        });
        var source = (javax.sql.DataSource) java.lang.reflect.Proxy.newProxyInstance(javax.sql.DataSource.class.getClassLoader(), new Class<?>[]{javax.sql.DataSource.class}, (proxy, m, args) -> connexion);
        var depot = new DepotJdbc(source);
        verifier(depot.transaction(s -> "ok").equals("ok"), "Résultat après validation");
        verifier(appels.equals(List.of("setAutoCommit", "commit", "close")), "Commit puis fermeture");
        appels.clear();
        erreur(409, () -> depot.transaction(s -> {
            throw Erreur.conflit("REFERENCE_EXISTANTE");
        }));
        verifier(appels.equals(List.of("setAutoCommit", "rollback", "close")), "Rollback puis fermeture");
    }

    public static void main(String[] args) {
        achatEtJournal();
        droitsEtWorkflow();
        frontiereTransactionnelle();
        System.out.println("Trois contrats Java vérifiés : achat et journal, droits et workflow, frontière transactionnelle JDBC.");
    }
}
