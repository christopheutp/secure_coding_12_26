package fr.logistique.expedition;

import java.util.*;

import static fr.logistique.expedition.Modeles.*;

public final class Registre {
    private final Map<String, Expedition> donnees = new LinkedHashMap<>();

    public synchronized boolean contient(String ref) {
        return donnees.containsKey(ref);
    }

    // Vérifier tous les conflits avant de modifier le registre garantit un enregistrement local atomique.
    public synchronized void enregistrer(List<Expedition> lot) {
        Set<String> refs = new HashSet<>();
        for (var e : lot)
            if (!refs.add(e.reference()) || donnees.containsKey(e.reference())) throw new Erreur(Erreur.Code.CONFLIT);
        for (var e : lot) donnees.put(e.reference(), e);
    }

    public synchronized List<Expedition> liste() {
        return List.copyOf(donnees.values());
    }
}
