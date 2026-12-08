package fr.commercial;

import fr.commercial.repo.ShopRepository;
import fr.commercial.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = {"/schema.sql", "/data.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ShopIntegrationTest {
    @Autowired
    ShopRepository repo;
    @Autowired
    JdbcTemplate db;
    @Autowired
    MockMvc mvc;
    @Autowired
    OrderService orders;
    @Autowired
    Reports reports;
    private static final String CONDITION = "' OR '1'='1";
    private static final String HTML = "<script>alert('XSS')</script>";

    @ParameterizedTest
    @ValueSource(strings = {"/", "/produits", "/clients", "/commandes", "/factures", "/avis", "/exports"})
    void pages(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(content().string(containsString("COMPTOIR PRO")));
    }

    @Test
    void normalSearch() {
        assertEquals(1, repo.search("Clavier").size());
    }

    @Test
    void hiddenProductNotReturned() {
        assertTrue(repo.search("Prototype interne").isEmpty());
    }

    @Test
    void injectedSearchReturnsNothing() {
        assertTrue(repo.search(CONDITION).isEmpty());
    }

    @Test
    void normalPriceChange() {
        assertEquals(1, repo.changePrice("P01", new BigDecimal("40.00")));
        assertEquals(new BigDecimal("40.00"), repo.find("P01").price());
    }

    @Test
    void injectedPriceChangeDoesNotModifyRows() {
        assertEquals(0, repo.changePrice(CONDITION, BigDecimal.ONE));
        assertEquals(new BigDecimal("49.90"), repo.find("P01").price());
        assertEquals(new BigDecimal("999.00"), db.queryForObject("SELECT price FROM products WHERE code='P04'", BigDecimal.class));
    }

    @Test
    void normalDelete() {
        assertEquals(1, repo.deleteProduct("P02"));
        assertEquals(2, repo.products().size());
    }

    @Test
    void injectedDeleteDoesNotDeleteRows() {
        assertEquals(0, repo.deleteProduct(CONDITION));
        assertEquals(4, db.queryForObject("SELECT COUNT(*) FROM products", Integer.class));
    }

    @Test
    void normalCustomerCreation() {
        assertEquals(1, repo.addCustomer("Client Test", "Lille"));
        assertEquals(4, repo.customers().size());
    }

    @Test
    void apostropheInCustomerName() {
        assertEquals(1, repo.addCustomer("L'Atelier", "Lille"));
        assertEquals(1, db.queryForObject("SELECT COUNT(*) FROM customers WHERE name=?", Integer.class, "L'Atelier"));
    }

    @Test
    void customerCityIsLiteral() {
        assertEquals(1, repo.addCustomer("Client Test", "Ville d'Avray"));
        assertEquals(1, db.queryForObject("SELECT COUNT(*) FROM customers WHERE city=?", Integer.class, "Ville d'Avray"));
    }

    @Test
    void reflectedXss() throws Exception {
        mvc.perform(get("/produits").param("q", HTML)).andExpect(status().isOk()).andExpect(content().string(not(containsString("<script>alert")))).andExpect(content().string(containsString("&lt;script&gt;")));
    }

    @Test
    void storedXss() throws Exception {
        mvc.perform(post("/avis").param("author", "Client").param("body", HTML)).andExpect(status().is3xxRedirection());
        assertEquals(HTML, db.queryForObject("SELECT body FROM reviews WHERE author='Client'", String.class));
        mvc.perform(get("/avis")).andExpect(content().string(not(containsString("<script>alert")))).andExpect(content().string(containsString("&lt;script&gt;")));
    }

    @Test
    void invalidProductRejectedByServer() throws Exception {
        mvc.perform(post("/produits/ajout").param("code", "P10").param("name", "Produit").param("price", "-10").param("stock", "-1")).andExpect(status().isBadRequest());
        assertEquals(4, db.queryForObject("SELECT COUNT(*) FROM products", Integer.class));
    }

    @Test
    void normalProductAdded() throws Exception {
        mvc.perform(post("/produits/ajout").param("code", "P10").param("name", "Casque").param("price", "39.90").param("stock", "5")).andExpect(status().is3xxRedirection());
        assertEquals(new BigDecimal("39.90"), repo.find("P10").price());
    }

    @Test
    void normalOrder() {
        String id = orders.place(1, "P01", 2, 0, 1.0);
        assertEquals(new BigDecimal("119.76"), repo.order(id).get("TOTAL"));
        assertEquals(28, repo.find("P01").stock());
    }

    @Test
    void invalidOrderDoesNotChangeStock() {
        assertThrows(IllegalArgumentException.class, () -> orders.place(1, "P01", -1, 0, 1.0));
        assertEquals(30, repo.find("P01").stock());
        assertTrue(repo.orders().isEmpty());
    }

    @Test
    void oldOrderKeepsPrice() {
        String id = orders.place(1, "P01", 1, 0, 1.0);
        repo.changePrice("P01", BigDecimal.ONE);
        assertEquals(new BigDecimal("49.90"), repo.order(id).get("UNIT_PRICE"));
    }

    @Test
    void normalReport() throws Exception {
        assertTrue(reports.report("stock").contains("Rapport stock"));
    }

    @Test
    void modifiedReportRejected() {
        assertThrows(IllegalArgumentException.class, () -> reports.report("unexpected"));
    }

    @Test
    void unknownReportRejected() {
        assertThrows(IllegalArgumentException.class, () -> reports.report("autre"));
    }
}
