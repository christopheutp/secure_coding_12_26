package fr.securelab;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Une validation à deux personnes perd son intérêt si l'auteur peut approuver sa propre demande. La séparation des
 * responsabilités doit être une règle métier.
 */
@RestController
@RequestMapping("/api/design")
public class Design {
    // Les identités sont des données de test fixes, pas des identités d'authentification.
    private final String creator = "alice";

    @GetMapping("/vulnerable/{reviewer}")
    public ResponseEntity<?> vulnerable(@PathVariable String reviewer) {
        if (!reviewer.equals("alice") && !reviewer.equals("bob")) return ResponseEntity.badRequest().build();
        // Les deux personnes sont habilitées à approuver : la séparation manque.
        return ResponseEntity.ok(Map.of("state", "APPROVED", "author", creator, "reviewer", reviewer));
    }

    @GetMapping("/corrige/{reviewer}")
    public ResponseEntity<?> corrige(@PathVariable String reviewer) {
        if (!reviewer.equals("alice") && !reviewer.equals("bob")) return ResponseEntity.badRequest().build();
        // La règle métier exige deux personnes distinctes, même si les deux sont habilitées.
        if (creator.equals(reviewer))
            return ResponseEntity.status(409).body(Map.of("state", "PENDING", "message", "Auto-approbation interdite"));
        return ResponseEntity.ok(Map.of("state", "APPROVED", "author", creator, "reviewer", reviewer));
    }
}
