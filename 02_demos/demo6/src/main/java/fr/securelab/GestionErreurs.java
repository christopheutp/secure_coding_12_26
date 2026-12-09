package fr.securelab;

import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Une erreur technique est journalisée côté serveur et convertie en réponse sans détails internes.
@RestControllerAdvice(assignableTypes = LaboratoireController.class)
public class GestionErreurs {
    @ExceptionHandler(Exceptions.EcritureImpossible.class)
    public ResponseEntity<Resultat> erreurEcriture(Exceptions.EcritureImpossible e) {
        LoggerFactory.getLogger(GestionErreurs.class).warn("Échec d'une opération d'entrée/sortie : {}", e.getClass().getSimpleName());
        return ResponseEntity.status(500).body(new Resultat(500, "Écrire dans un dossier absent", "Opération impossible\nFichier réellement créé : " + e.fichierCree(), "L'erreur technique est propagée ; aucun succès n'est annoncé."));
    }
}
