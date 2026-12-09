package fr.logistique.expedition;

import java.util.*;
import java.util.logging.*;

import static fr.logistique.expedition.Modeles.*;
import static fr.logistique.expedition.Erreur.Code.*;

public final class Contrat {
    private static void exige(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void scenario(String nom) throws Exception {
        try (var p = new Partenaires()) {
            var registre = new Registre();
            var messages = new ArrayList<String>();
            Logger log = Logger.getAnonymousLogger();
            log.setUseParentHandlers(false);
            log.addHandler(new Handler() {
                public void publish(LogRecord r) {
                    messages.add(r.getMessage());
                }

                public void flush() {
                }

                public void close() {
                }
            });
            var service = new ExpeditionService(p, registre, log);
            var a = new Colis("EXP-1001", 1000, "nord", p.destination("nord").toString());
            var b = new Colis("EXP-1002", 2000, "sud", p.destination("sud").toString());
            Erreur.Code attendu = null;
            int appels = 2;
            switch (nom) {
                case "normal", "logs", "doublon" -> {
                }
                case "poids" -> {
                    b = new Colis(b.reference(), 0, b.transporteur(), b.destination());
                    attendu = ENTREE;
                    appels = 0;
                }
                case "interne" -> {
                    b = new Colis(b.reference(), 2000, "sud", p.base() + "/interne");
                    attendu = DESTINATION;
                    appels = 0;
                }
                case "incoherent" -> {
                    b = new Colis(b.reference(), 2000, "sud", a.destination());
                    attendu = DESTINATION;
                    appels = 0;
                }
                case "uri" -> {
                    b = new Colis(b.reference(), 2000, "sud", "http://[");
                    attendu = DESTINATION;
                    appels = 0;
                }
                case "refus" -> {
                    b = new Colis(b.reference(), 7001, "sud", b.destination());
                    attendu = REFUS;
                }
                case "indispo" -> {
                    b = new Colis(b.reference(), 7002, "sud", b.destination());
                    attendu = PARTENAIRE;
                }
                case "redirect" -> {
                    b = new Colis(b.reference(), 7003, "sud", b.destination());
                    attendu = PARTENAIRE;
                }
                case "timeout" -> {
                    b = new Colis(b.reference(), 7004, "sud", b.destination());
                    attendu = DELAI;
                }
                default -> throw new IllegalArgumentException(nom);
            }
            var demande = new Demande(List.of(a, b), "CONTACT_PRIVE\nINFO FAUSSE_LIGNE", "TOKEN_SECRET_FICTIF");
            String id;
            try {
                var bilan = service.confirmer(demande);
                exige(attendu == null, "Erreur attendue : " + attendu);
                id = bilan.identifiant();
                exige(bilan.expeditions().size() == 2, "Lot incomplet");
            } catch (Erreur e) {
                exige(attendu == e.code, "Code attendu " + attendu + ", obtenu " + e.code);
                id = e.identifiant;
            }
            exige(registre.liste().size() == (attendu == null ? 2 : 0), "État du registre incorrect");
            exige(p.compteurs().get("appels") == appels, "Nombre d'appels incorrect");
            exige(p.compteurs().get("internes") == 0, "Accès interne interdit");
            exige(id != null && !id.isBlank(), "Identifiant absent");
            String correlation = id;
            exige(messages.size() == 2 && messages.stream().allMatch(m -> m.contains(correlation)), "Corrélation des journaux");
            exige(messages.stream().noneMatch(m -> m.contains("CONTACT_PRIVE") || m.contains("TOKEN_SECRET") || m.contains("FAUSSE_LIGNE") || m.contains("\n")), "Données libres dans les journaux");
            exige(messages.get(1).contains(attendu == null ? "SUCCES" : "ECHEC"), "Résultat non journalisé");
            if (nom.equals("doublon")) {
                try {
                    service.confirmer(demande);
                    throw new AssertionError("Conflit attendu");
                } catch (Erreur e) {
                    exige(e.code == CONFLIT, "Conflit attendu");
                }
                exige(registre.liste().size() == 2 && p.compteurs().get("appels") == 2, "Doublon : effet inattendu");
            }
        }
    }

    public static void main(String[] args) throws Exception {
        for (String n : List.of("normal", "poids", "interne", "incoherent", "uri", "refus", "indispo", "redirect", "timeout", "logs", "doublon")) {
            scenario(n);
            System.out.println(n + " OK");
        }
    }
}
