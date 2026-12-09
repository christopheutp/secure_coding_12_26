package fr.securelab;

import org.springframework.web.bind.annotation.*;

/**
 * Lier directement un JSON à un objet interne peut exposer des attributs protégés. Un DTO limite les champs
 * modifiables.
 */
@RestController
@RequestMapping("/api/mass")
public class MassAssignment {
    public static class Profile {
        public String displayName = "Alice";
        public String role = "USER";
    }

    // DTO : objet représentant uniquement les données autorisées en entrée.
    public record ProfileInput(String displayName) {
    }

    @PostMapping("/vulnerable")
    public Profile vulnerable(@RequestBody Profile profile) {
        // Jackson peut affecter tous les champs publics, y compris role.
        return profile;
    }

    @PostMapping("/corrige")
    public Profile corrige(@RequestBody ProfileInput input) {
        // Le rôle interne reste sous contrôle du serveur.
        Profile profile = new Profile();
        profile.displayName = input.displayName();
        return profile;
    }
}
