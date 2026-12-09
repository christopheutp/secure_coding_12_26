package fr.securelab;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Les scénarios sont fermés : aucune URL, expression ou document arbitraire n'est accepté.
@RestController
@RequestMapping("/api")
public class LaboratoireController {
    @PostMapping("/{faille}/{version}/{cas}")
    public ResponseEntity<Resultat> executer(@PathVariable String faille, @PathVariable String version, @PathVariable String cas) throws Exception {
        if (!version.equals("vulnerable") && !version.equals("corrige")) return ResponseEntity.badRequest().build();
        if (!cas.equals("normal") && !cas.equals("anormal")) return ResponseEntity.badRequest().build();
        boolean corrige = version.equals("corrige"), anormal = cas.equals("anormal");
        Resultat r = switch (faille) {
            case "xxe" -> Xxe.executer(corrige, anormal);
            case "xpath" -> XPathInjection.executer(corrige, anormal);
            case "ssrf" -> Ssrf.executer(corrige, anormal);
            case "exceptions" -> Exceptions.executer(corrige, anormal);
            case "logs" -> Journalisation.executer(corrige, anormal);
            default -> null;
        };
        return r == null ? ResponseEntity.notFound().build() : ResponseEntity.status(r.status()).body(r);
    }
}
