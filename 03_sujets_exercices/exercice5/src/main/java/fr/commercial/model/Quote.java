package fr.commercial.model;

import java.math.BigDecimal;

public class Quote {
    private Product product;
    private final int quantity;

    // Le devis utilise le produit courant.
    public Quote(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        // Aucun prix conservé.
    }

    public void refreshCatalog(Product updated) {
        this.product = updated;
    }

    public OrderLine line() {
        return new OrderLine(product.code(), product.name(), product.price(), quantity);
    }
}
