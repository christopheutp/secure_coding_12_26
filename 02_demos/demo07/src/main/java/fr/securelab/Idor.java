package fr.securelab;

import java.util.Map;
import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Un identifiant ne constitue pas une autorisation. Vérifier le propriétaire avant de restituer une ressource privée.
 */
@RestController
@RequestMapping("/api/idor")
public class Idor {
    record Resource(int id, String owner, String content) {
    }

    private final Map<Integer, Resource> resources = Map.of(1, new Resource(1, "alice", "Contenu privé A"), 2, new Resource(2, "bob", "Contenu privé B"));

    @GetMapping("/vulnerable/{id}")
    public ResponseEntity<?> vulnerable(@PathVariable int id, Principal principal) {
        // La connexion est vérifiée, mais pas le droit sur la ressource demandée.
        Resource resource = resources.get(id);
        if (resource == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(resource);
    }

    @GetMapping("/corrige/{id}")
    public ResponseEntity<?> corrige(@PathVariable int id, Principal principal) {
        Resource resource = resources.get(id);
        if (resource == null) return ResponseEntity.notFound().build();
        // L'identité provient de Spring Security, jamais d'un paramètre fourni par le client.
        if (!resource.owner().equals(principal.getName())) {
            return ResponseEntity.status(403).body(Map.of("message", "Accès interdit"));
        }
        return ResponseEntity.ok(resource);
    }
}
