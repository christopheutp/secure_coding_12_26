package fr.catalogue.commandes;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Controller
@RequestMapping("/commandes")
public class CommandController {
    private static final boolean WINDOWS = System.getProperty("os.name").toLowerCase(Locale.ROOT).startsWith("windows");

    @GetMapping
    public String page() { return "commandes"; }

    @PostMapping
    public String compare(@RequestParam String scenario, Model model) throws Exception {
        // Seuls deux scénarios prédéfinis sont exécutables depuis cette application locale.
        String name = switch (scenario) {
            case "normal" -> "stock";
            case "injection" -> WINDOWS ? "stock & echo ACTION_IMPREVUE" : "stock; echo ACTION_IMPREVUE";
            default -> throw new IllegalArgumentException("Scénario inconnu");
        };
        model.addAttribute("name", name);
        model.addAttribute("vulnerable", reportVulnerable(name));
        model.addAttribute("secure", reportSecure(name));
        return "commandes";
    }

    // Le shell interprète le séparateur comme le début d'une seconde commande.
    String reportVulnerable(String name) throws Exception {
        return execute("echo Rapport " + name);
    }

    // La saisie choisit une opération fixe ; elle ne devient jamais une commande.
    String reportSecure(String name) throws Exception {
        return switch (name) {
            case "stock" -> execute("echo Rapport stock");
            case "ventes" -> execute("echo Rapport ventes");
            default -> "Rapport refusé";
        };
    }

    private String execute(String command) throws Exception {
        Process process = (WINDOWS ? new ProcessBuilder("cmd.exe", "/d", "/c", command)
                : new ProcessBuilder("/bin/sh", "-c", command)).redirectErrorStream(true).start();
        try (var output = process.getInputStream()) {
            String result = new String(output.readAllBytes(), StandardCharsets.UTF_8).strip();
            if (process.waitFor() != 0) throw new IllegalStateException("Commande en échec");
            return result;
        }
    }
}
