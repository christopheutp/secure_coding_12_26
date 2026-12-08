package fr.catalogue.sql;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/sql")
public class SqlController {
    private final JdbcTemplate jdbc;
    public SqlController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping
    public String page(Model model) {
        model.addAttribute("vulnerableRows", jdbc.queryForList("SELECT * FROM product_vulnerable ORDER BY id"));
        model.addAttribute("secureRows", jdbc.queryForList("SELECT * FROM product_secure ORDER BY id"));
        return "sql";
    }

    @PostMapping("/search")
    public String search(@RequestParam String name, Model model) {
        model.addAttribute("vulnerable", searchVulnerable(name));
        model.addAttribute("secure", searchSecure(name));
        model.addAttribute("searched", name);
        return page(model);
    }

    // Le nom est ajouté au SQL : il peut fermer les guillemets SQL et changer le filtre.
    public List<Map<String,Object>> searchVulnerable(String name) {
        return jdbc.queryForList("SELECT id,name,price FROM product WHERE published=TRUE AND name='" + name + "'");
    }

    // JdbcTemplate utilise une requête préparée : le nom reste une donnée, pas une instruction SQL.
    public List<Map<String,Object>> searchSecure(String name) {
        return jdbc.queryForList("SELECT id,name,price FROM product WHERE published=TRUE AND name=?", name);
    }

    @PostMapping("/price")
    public String price(@RequestParam String name, Model model) {
        model.addAttribute("changedVulnerable", priceVulnerable(name));
        model.addAttribute("changedSecure", priceSecure(name));
        return page(model);
    }

    // La remise doit concerner uniquement le produit demandé, pas tout le catalogue.
    public int priceVulnerable(String name) {
        return jdbc.update("UPDATE product_vulnerable SET price=10 WHERE published=TRUE AND name='" + name + "'");
    }

    // Le paramètre ne peut pas modifier la condition WHERE.
    public int priceSecure(String name) {
        return jdbc.update("UPDATE product_secure SET price=10 WHERE published=TRUE AND name=?", name);
    }

    @PostMapping("/reset")
    public String reset() {
        jdbc.update("DELETE FROM product_vulnerable");
        jdbc.update("DELETE FROM product_secure");
        jdbc.update("INSERT INTO product_vulnerable SELECT * FROM product");
        jdbc.update("INSERT INTO product_secure SELECT * FROM product");
        return "redirect:/sql";
    }
}
