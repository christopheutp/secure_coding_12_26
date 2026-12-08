package fr.catalogue.validation;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/validation")
public class ValidationController {
    @GetMapping
    public String page() { return "validation"; }

    @PostMapping
    public String compare(@RequestParam BigDecimal price, @RequestParam int quantity, Model model) {
        model.addAttribute("vulnerable", validateVulnerable(price, quantity));
        model.addAttribute("secure", validateSecure(price, quantity));
        return "validation";
    }

    // Le formulaire peut être contourné : le serveur accepte même un prix négatif.
    public String validateVulnerable(BigDecimal price, int quantity) {
        return "Accepté : prix " + price + " €, quantité " + quantity;
    }

    // Le serveur vérifie lui-même les règles métier, quelle que soit l'origine de la demande.
    public String validateSecure(BigDecimal price, int quantity) {
        if (price.signum() <= 0 || price.compareTo(new BigDecimal("10000")) > 0 || quantity < 0 || quantity > 1000) {
            return "Refusé : prix entre 0,01 et 10 000 €, quantité entre 0 et 1 000.";
        }
        if (price.compareTo(new BigDecimal("0.01")) < 0) return "Refusé : prix inférieur à 0,01 €.";
        return validateVulnerable(price, quantity);
    }
}
