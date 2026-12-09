package fr.commercial.repo;

import fr.commercial.model.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Repository
public class ShopRepository {
    private final JdbcTemplate db;
    private final RowMapper<Product> product = (r, n) -> new Product(r.getString("code"), r.getString("name"), r.getBigDecimal("price"), r.getInt("stock"), r.getBoolean("published"));

    public ShopRepository(JdbcTemplate db) {
        this.db = db;
    }

    public List<Product> products() {
        return db.query("SELECT * FROM products WHERE published=true ORDER BY code", product);
    }

    public List<Product> search(String name) {
        // Injection SQL
        //return db.query("SELECT * FROM products WHERE published=true AND name='" + name + "'", product);
        return db.query("SELECT * FROM products WHERE published=true AND name=?", product, name);
    }

    public Product find(String code) {
        return db.queryForObject("SELECT * FROM products WHERE code=? AND published=true", product, code);
    }

    public int addProduct(String code, String name, BigDecimal price, int stock) {
        return db.update("INSERT INTO products(code,name,price,stock,published) VALUES(?,?,?,?,true)", code, name, price, stock);
    }

    public int changePrice(String code, BigDecimal price) {
        //return db.update("UPDATE products SET price=" + price + " WHERE published=true AND code='" + code + "'");
        return db.update("UPDATE products SET price=? WHERE published=true AND code=?", price,code);
    }

    public int deleteProduct(String code) {
        //return db.update("DELETE FROM products WHERE published=true AND code='" + code + "'");
        return db.update("DELETE FROM products WHERE published=true AND code=?",code);
    }

    public List<Map<String, Object>> customers() {
        return db.queryForList("SELECT * FROM customers ORDER BY id");
    }

    public int addCustomer(String name, String city) {
        //return db.update("INSERT INTO customers(name,city) VALUES('" + name + "','" + city + "')");
        return db.update("INSERT INTO customers(name,city) VALUES(?,?)",name,city);
    }

    public String customerName(long id) {
        return db.queryForObject("SELECT name FROM customers WHERE id=?", String.class, id);
    }

    public int takeStock(String code, int quantity) {
        return db.update("UPDATE products SET stock=stock-? WHERE code=? AND stock>=?", quantity, code, quantity);
    }

    public void addOrder(String id, long customer, String name, String code, String productName, BigDecimal unit, int quantity, int discount, BigDecimal total) {
        db.update("INSERT INTO orders VALUES(?,?,?,?,?,?,?,?,?)", id, customer, name, code, productName, unit, quantity, discount, total);
    }

    public List<Map<String, Object>> orders() {
        return db.queryForList("SELECT * FROM orders ORDER BY id");
    }

    public Map<String, Object> order(String id) {
        return db.queryForMap("SELECT * FROM orders WHERE id=?", id);
    }

    public void review(String author, String body) {
        db.update("INSERT INTO reviews(author,body) VALUES(?,?)", author, body);
    }

    public List<Map<String, Object>> reviews() {
        return db.queryForList("SELECT * FROM reviews ORDER BY id");
    }
}
