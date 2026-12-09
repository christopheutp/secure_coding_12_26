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

    @ExceptionHandler(Erreur.class)
    public ResponseEntity<ReponseErreur> metier(Erreur e) {
        return reponse(e.code, e.identifiant == null ? UUID.randomUUID().toString() : e.identifiant);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ReponseErreur> json() {
        return journaliser(Erreur.Code.ENTREE);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ReponseErreur> inattendue() {
        return journaliser(Erreur.Code.INTERNE);
    }

    private ResponseEntity<ReponseErreur> journaliser(Erreur.Code code) {
        String id = UUID.randomUUID().toString();
        AUDIT.warning("EXPEDITION_ECHEC id=" + id + " code=" + code.name());
        return reponse(code, id);
    }

    private ResponseEntity<ReponseErreur> reponse(Erreur.Code code, String id) {
        return ResponseEntity.status(code.statut).body(new ReponseErreur(id, code.name(), code.message));
    }
}
