package fr.logistique.expedition;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.logging.Logger;

import static fr.logistique.expedition.Modeles.*;

@RestControllerAdvice
public class GestionErreurs {
    private static final Logger AUDIT = Logger.getLogger("fr.logistique.audit");

    // TODO Q5 — Associer les exceptions métier, JSON et techniques à des réponses HTTP sûres.
    private ResponseEntity<ReponseErreur> reponse(Erreur.Code code, String id) {
        return ResponseEntity.status(code.statut).body(new ReponseErreur(id, code.name(), code.message));
    }
}
