package fr.commercial.web;

import fr.commercial.repo.ShopRepository;
import fr.commercial.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Map;

@Controller
public class ShopController {
    private final ShopRepository repo;
    private final OrderService orders;
    private final InvoiceFiles files;
    private final Reports reports;
    private final Billing billing = new Billing();
    private final Rules rules = new Rules();

    public ShopController(ShopRepository repo, OrderService orders, InvoiceFiles files, Reports reports) {
        this.repo = repo;
        this.orders = orders;
        this.files = files;
        this.reports = reports;
    }

    @GetMapping("/")
    public String home(Model m) {
        m.addAttribute("products", repo.products().size());
        m.addAttribute("customers", repo.customers().size());
        m.addAttribute("orders", repo.orders().size());
        return "index";
    }

    @GetMapping("/produits")
    public String products(@RequestParam(defaultValue = "") String q, Model m) {
        m.addAttribute("q", q);
        m.addAttribute("products", q.isEmpty() ? repo.products() : repo.search(q));
        return "products";
    }

    @PostMapping("/produits/ajout")
    public String add(@RequestParam String code, @RequestParam String name, @RequestParam String price, @RequestParam int stock, RedirectAttributes r) {
        BigDecimal amount = billing.parsePrice(price);
        rules.product(code, name, amount, stock);
        repo.addProduct(code, name, amount, stock);
        r.addFlashAttribute("message", "Produit ajouté");
        return "redirect:/produits";
    }

    @PostMapping("/produits/prix")
    public String price(@RequestParam String code, @RequestParam String price, RedirectAttributes r) {
        BigDecimal amount = billing.parsePrice(price);
        rules.product("PRIX", "Tarif", amount, 0);
        repo.changePrice(code, amount);
        r.addFlashAttribute("message", "Tarif enregistré");
        return "redirect:/produits";
    }

    @PostMapping("/produits/suppression")
    public String delete(@RequestParam String code) {
        repo.deleteProduct(code);
        return "redirect:/produits";
    }

    @GetMapping("/clients")
    public String customers(Model m) {
        m.addAttribute("customers", repo.customers());
        return "customers";
    }

    @PostMapping("/clients")
    public String addCustomer(@RequestParam String name, @RequestParam String city) {
        if (name.isBlank() || city.isBlank() || name.length() > 100 || city.length() > 100)
            throw new IllegalArgumentException("Client invalide");
        repo.addCustomer(name, city);
        return "redirect:/clients";
    }

    @GetMapping("/commandes")
    public String orders(Model m) {
        m.addAttribute("orders", repo.orders());
        m.addAttribute("customers", repo.customers());
        m.addAttribute("products", repo.products());
        return "orders";
    }

    @PostMapping("/commandes")
    public String place(@RequestParam long customer, @RequestParam String code, @RequestParam long quantity, @RequestParam int discount, @RequestParam double weight) {
        orders.place(customer, code, quantity, discount, weight);
        return "redirect:/commandes";
    }

    @GetMapping("/factures")
    public String invoices(Model m) {
        m.addAttribute("orders", repo.orders());
        return "invoices";
    }

    @PostMapping("/factures/creation")
    public String createInvoice(@RequestParam String id, RedirectAttributes r) throws Exception {
        Map<String, Object> o = repo.order(id);
        files.save(id + ".txt", "Facture " + id + "\nClient : " + o.get("CUSTOMER_NAME") + "\nProduit : " + o.get("PRODUCT_NAME") + "\nQuantité : " + o.get("QUANTITY") + "\nTotal TTC : " + o.get("TOTAL") + " EUR\n");
        r.addFlashAttribute("message", "Facture créée : " + id + ".txt");
        return "redirect:/factures";
    }

    @GetMapping(value = "/factures/lecture", produces = "text/plain;charset=UTF-8")
    @ResponseBody
    public String read(@RequestParam String name) throws Exception {
        return files.read(name);
    }

    @PostMapping("/factures/import")
    public String preview(@RequestParam MultipartFile document, Model m) throws Exception {
        m.addAttribute("preview", files.preview(document.getInputStream()));
        m.addAttribute("orders", repo.orders());
        return "invoices";
    }

    @GetMapping("/avis")
    public String reviews(Model m) {
        m.addAttribute("reviews", repo.reviews());
        return "reviews";
    }

    @PostMapping("/avis")
    public String review(@RequestParam String author, @RequestParam String body) {
        if (author.isBlank() || body.isBlank() || author.length() > 100 || body.length() > 2000)
            throw new IllegalArgumentException("Avis invalide");
        repo.review(author, body);
        return "redirect:/avis";
    }

    @GetMapping("/exports")
    public String exports() {
        return "exports";
    }

    @PostMapping("/exports")
    public String report(@RequestParam String selection, Model m) throws Exception {
        m.addAttribute("result", reports.report(selection));
        return "exports";
    }

    @ExceptionHandler({IllegalArgumentException.class, ArithmeticException.class, java.io.IOException.class, org.springframework.dao.DataAccessException.class})
    public String error(Exception e, Model m, jakarta.servlet.http.HttpServletResponse response) {
        response.setStatus(400);
        m.addAttribute("error", "Opération refusée : données invalides ou document indisponible.");
        return "error";
    }
}
