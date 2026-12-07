package fr.expenses;

import java.nio.file.AccessDeniedException;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class ExpenseController {
    private final ExpenseRepository repository;

    public ExpenseController(ExpenseRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String home(Principal principal, Model model) {
        model.addAttribute("username", principal.getName());
        model.addAttribute("reports", repository.findByOwner(principal.getName()));
        return "home";
    }

    @GetMapping("/expenses/{id}")
    public String expense(@PathVariable("id") long id, Authentication authentication, Model model) {
        ExpenseReport report = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        // Q1 seul le proprietaire et les managers peuvent consulter cette note de frais
        boolean owner = report.owner().equals(authentication.getName());
        boolean manager = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_MANAGER".equals(authority.getAuthority()));
        if(!owner && !manager) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Non Autorisee");
        }
        model.addAttribute("report", report);
        return "expense";
    }

    @GetMapping("/management")
    public String management(Model model) {
        model.addAttribute("reports", repository.findAll());
        return "management";
    }
}
