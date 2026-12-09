package fr.billetterie;

import java.util.List;
import java.util.function.Function;

import static fr.billetterie.Modeles.*;

public interface Depot {
    <T> T transaction(Function<Session, T> action);

    interface Session {
        List<Evenement> rechercher(String terme);

        Evenement evenement(String id);

        Reservation reservation(String reference);

        List<Reservation> reservationsClient(String client);

        List<Reservation> reservationsToutes();

        void retirerPlaces(String id, int nombre);

        void restituerPlaces(String id, int nombre);

        void inserer(Reservation reservation);

        void modifierRemboursement(String reference, String statut, String demandeur, String validateur);
    }
}
