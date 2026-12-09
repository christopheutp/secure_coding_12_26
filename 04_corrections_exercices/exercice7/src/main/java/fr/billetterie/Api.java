package fr.billetterie;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import static fr.billetterie.Modeles.*;

@RestController
@RequestMapping("/api")
public class Api {
    private final Billetterie service;

    public Api(Billetterie service) {
        this.service = service;
    }

    private Acteur acteur(Authentication a) {
        String role = a.getAuthorities().iterator().next().getAuthority().replaceFirst("^ROLE_", "");
        return new Acteur(a.getName(), role);
    }

    @GetMapping("/session")
    Map<String, String> session(Authentication a, CsrfToken token) {
        Acteur u = acteur(a);
        return Map.of("nom", u.nom(), "role", u.role(), "csrf", token.getToken(), "header", token.getHeaderName());
    }

    @GetMapping("/evenements")
    Object evenements(@RequestParam(defaultValue = "") String q) {
        return service.rechercher(q);
    }

    @GetMapping("/reservations")
    Object reservations(Authentication a) {
        return service.reservations(acteur(a));
    }

    @GetMapping("/reservations/{reference}")
    Object consulter(Authentication a, @PathVariable String reference) {
        return service.consulter(acteur(a), reference);
    }

    @PostMapping("/achats")
    @ResponseStatus(HttpStatus.CREATED)
    Object acheter(Authentication a, @RequestBody Achat achat) {
        return service.acheter(acteur(a), achat);
    }

    @PostMapping("/remboursements/{reference}/demande")
    Object demander(Authentication a, @PathVariable String reference, @RequestBody Decision decision) {
        return service.demanderRemboursement(acteur(a), reference, decision);
    }

    @PostMapping("/remboursements/{reference}/validation")
    Object valider(Authentication a, @PathVariable String reference, @RequestBody Decision decision) {
        return service.approuverRemboursement(acteur(a), reference, decision);
    }
}
