package fr.billetterie;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;
import java.util.function.Function;

import static fr.billetterie.Modeles.*;

public final class DepotJdbc implements Depot {
    private final DataSource source;

    public DepotJdbc(DataSource source) {
        this.source = source;
    }

    public <T> T transaction(Function<Session, T> action) {
        try (Connection c = source.getConnection()) {
            c.setAutoCommit(false);
            try {
                T resultat = action.apply(new SessionJdbc(c));
                c.commit();
                return resultat;
            } catch (RuntimeException | SQLException e) {
                try {
                    c.rollback();
                } catch (SQLException rollback) {
                    e.addSuppressed(rollback);
                }
                if (e instanceof RuntimeException runtime) throw runtime;
                throw new IllegalStateException("Transaction indisponible", e);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Connexion indisponible", e);
        }
    }

    private static final class SessionJdbc implements Session {
        private final Connection c;

        SessionJdbc(Connection c) {
            this.c = c;
        }

        private static Evenement lireEvenement(ResultSet rs) throws SQLException {
            return new Evenement(rs.getString("id"), rs.getString("titre"), rs.getInt("prix_centimes"), rs.getInt("places"), rs.getBoolean("publie"));
        }

        private static Reservation lireReservation(ResultSet rs) throws SQLException {
            return new Reservation(rs.getString("reference"), rs.getString("client"), rs.getString("evenement_id"), rs.getInt("quantite"), rs.getInt("total_centimes"), rs.getString("courriel"), rs.getString("statut"), rs.getString("demandeur_remboursement"), rs.getString("validateur_remboursement"));
        }

        public List<Evenement> rechercher(String terme) {
            // Q2 — Le terme reste une donnée ; %, _ et ! sont recherchés littéralement.
            String motif = "%" + terme.toLowerCase(Locale.ROOT).replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
            String sql = "SELECT * FROM evenement WHERE publie = TRUE AND LOWER(titre) LIKE ? ESCAPE '!' ORDER BY id";
            try (var ps = c.prepareStatement(sql)) {
                ps.setString(1, motif);
                try (var rs = ps.executeQuery()) {
                    List<Evenement> resultats = new ArrayList<>();
                    while (rs.next()) resultats.add(lireEvenement(rs));
                    return resultats;
                }
            } catch (SQLException e) {
                throw technique(e);
            }
        }

        public Evenement evenement(String id) {
            try (var ps = c.prepareStatement("SELECT * FROM evenement WHERE id = ? FOR UPDATE")) {
                ps.setString(1, id);
                try (var rs = ps.executeQuery()) {
                    if (rs.next()) return lireEvenement(rs);
                }
                throw Erreur.absent();
            } catch (SQLException e) {
                throw technique(e);
            }
        }

        public Reservation reservation(String reference) {
            try (var ps = c.prepareStatement("SELECT * FROM reservation WHERE reference = ? FOR UPDATE")) {
                ps.setString(1, reference);
                try (var rs = ps.executeQuery()) {
                    if (rs.next()) return lireReservation(rs);
                }
                throw Erreur.absent();
            } catch (SQLException e) {
                throw technique(e);
            }
        }

        public List<Reservation> reservationsClient(String client) {
            return liste("SELECT * FROM reservation WHERE client = ? ORDER BY reference", client);
        }

        public List<Reservation> reservationsToutes() {
            return liste("SELECT * FROM reservation ORDER BY reference", null);
        }

        private List<Reservation> liste(String sql, String client) {
            try (var ps = c.prepareStatement(sql)) {
                if (client != null) ps.setString(1, client);
                try (var rs = ps.executeQuery()) {
                    List<Reservation> resultats = new ArrayList<>();
                    while (rs.next()) resultats.add(lireReservation(rs));
                    return resultats;
                }
            } catch (SQLException e) {
                throw technique(e);
            }
        }

        public void retirerPlaces(String id, int nombre) {
            try (var ps = c.prepareStatement("UPDATE evenement SET places = places - ? WHERE id = ? AND places >= ?")) {
                ps.setInt(1, nombre);
                ps.setString(2, id);
                ps.setInt(3, nombre);
                if (ps.executeUpdate() != 1) throw Erreur.conflit("PLACES_INSUFFISANTES");
            } catch (SQLException e) {
                throw technique(e);
            }
        }

        public void restituerPlaces(String id, int nombre) {
            try (var ps = c.prepareStatement("UPDATE evenement SET places = places + ? WHERE id = ?")) {
                ps.setInt(1, nombre);
                ps.setString(2, id);
                if (ps.executeUpdate() != 1) throw Erreur.absent();
            } catch (SQLException e) {
                throw technique(e);
            }
        }

        public void inserer(Reservation r) {
            try (var ps = c.prepareStatement("INSERT INTO reservation VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                ps.setString(1, r.reference());
                ps.setString(2, r.client());
                ps.setString(3, r.evenementId());
                ps.setInt(4, r.quantite());
                ps.setInt(5, r.totalCentimes());
                ps.setString(6, r.courriel());
                ps.setString(7, r.statut());
                ps.setString(8, r.demandeurRemboursement());
                ps.setString(9, r.validateurRemboursement());
                ps.executeUpdate();
            } catch (SQLException e) {
                if ("23505".equals(e.getSQLState())) throw Erreur.conflit("REFERENCE_EXISTANTE");
                throw technique(e);
            }
        }

        public void modifierRemboursement(String reference, String statut, String demandeur, String validateur) {
            try (var ps = c.prepareStatement("UPDATE reservation SET statut=?, demandeur_remboursement=?, validateur_remboursement=? WHERE reference=?")) {
                ps.setString(1, statut);
                ps.setString(2, demandeur);
                ps.setString(3, validateur);
                ps.setString(4, reference);
                if (ps.executeUpdate() != 1) throw Erreur.absent();
            } catch (SQLException e) {
                throw technique(e);
            }
        }

        private static IllegalStateException technique(SQLException e) {
            return new IllegalStateException("Accès aux données indisponible", e);
        }
    }
}
