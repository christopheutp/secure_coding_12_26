package fr.catalogue.xss;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Controller
@RequestMapping("/xss")
public class XssController {
    private final List<String> comments = new CopyOnWriteArrayList<>();

    @GetMapping
    public String page(@RequestParam(defaultValue="secure") String mode, Model model) {
        model.addAttribute("unsafe", "vulnerable".equals(mode));
        model.addAttribute("mode", "vulnerable".equals(mode) ? "vulnerable" : "secure");
        model.addAttribute("comments", comments);
        return "xss";
    }

    @PostMapping("/search")
    public String search(@RequestParam String text, @RequestParam String mode, Model model) {
        // Le même texte est affiché avec th:utext et th:text dans le HTML.
        model.addAttribute("searched", text);
        return page(mode, model);
    }

    @PostMapping("/comment")
    public String comment(@RequestParam String text, @RequestParam String mode) {
        // Le texte est enregistré tel quel ; la protection se fait au moment de l'affichage.
        comments.add(text);
        return "redirect:/xss?mode=" + ("vulnerable".equals(mode) ? "vulnerable" : "secure");
    }

    @PostMapping("/reset")
    public String reset() {
        comments.clear();
        return "redirect:/xss";
    }
}
