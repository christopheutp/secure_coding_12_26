package fr.securecoding.access;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;

@Controller
public class DocumentController {
    private record Document(String owner, String title, String content) {}

    private static final Map<Integer, Document> DOCUMENTS = Map.of(
            101, new Document("alice", "Dossier Alice", "Budget fictif : 1 200 EUR"),
            102, new Document("bob", "Dossier Bob", "Budget fictif : 8 400 EUR"));

    private final boolean strict;

    public DocumentController(@Value("${access.strict:true}") boolean strict) {
        this.strict = strict;
    }

    @GetMapping("/")
    String home(HttpServletRequest request, Authentication authentication, Model model) {
        HttpSession session = request.getSession();
        boolean connected = authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
        model.addAttribute("connected", connected);
        model.addAttribute("username", connected ? authentication.getName() : "Anonyme");
        model.addAttribute("fingerprint", fingerprint(session.getId()));
        model.addAttribute("strict", strict);
        return "home";
    }

    @GetMapping("/documents/{id}")
    String document(@PathVariable int id, Authentication authentication, Model model) {
        Document document = DOCUMENTS.get(id);
        if (document == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        // Le contrôle de propriété doit être effectué côté serveur pour chaque ressource.
        if (strict && !admin && !document.owner().equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès interdit");
        }
        model.addAttribute("title", document.title());
        model.addAttribute("owner", document.owner());
        model.addAttribute("content", document.content());
        return "document";
    }

    @GetMapping("/admin")
    String admin() {
        return "admin";
    }

    private String fingerprint(String sessionId) {
        // Ne pas afficher l'identifiant de session lui-même.
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(sessionId.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest, 0, 8);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 indisponible", ex);
        }
    }
}
