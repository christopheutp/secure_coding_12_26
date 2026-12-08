package fr.commercial.service;

import java.math.BigDecimal;

public class Rules {
    public void product(String code, String name, BigDecimal price, int stock) {
        if (code.isBlank() || name.isBlank()) throw new IllegalArgumentException("Produit incomplet");
    }

    public void quantity(int quantity, int stock) {
        if (quantity == 0) throw new IllegalArgumentException("Quantité invalide");
    }
}
