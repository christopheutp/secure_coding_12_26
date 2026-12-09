package fr.billetterie;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class GestionErreurs {
    @ExceptionHandler(Erreur.class)
    ResponseEntity<Map<String, String>> metier(Erreur e) {
        return ResponseEntity.status(e.statut()).body(Map.of("code", e.code()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, String>> format(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(Map.of("code", "FORMAT_INVALIDE"));
    }

    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<Map<String, String>> technique(IllegalStateException e) {
        return ResponseEntity.internalServerError().body(Map.of("code", "ERREUR_TECHNIQUE"));
    }
}
