package fr.commercial.service;

import java.math.BigDecimal;

public class Rules {
    public void product(String code, String name, BigDecimal price, int stock) {
        // validation
        // le serveur controle la reference le nom le prix et le stock
        //if (code.isBlank() || name.isBlank()) throw new IllegalArgumentException("Produit incomplet");
        if (!code.matches("[A-Z0-9-]{1,20}") || name.isBlank() || name.length() > 100
                || price.signum() <= 0 || price.compareTo(new BigDecimal("100000")) > 0
                || price.stripTrailingZeros().scale() > 2 || stock < 0 || stock > 100000)
            throw new IllegalArgumentException("Produit invalide");
    }

    public void quantity(int quantity, int stock) {
        // validation
        // une commande ne peut depasser un stock ni etre negatif
        //if (quantity == 0) throw new IllegalArgumentException("Quantité invalide");
        if (quantity < 1 || quantity > stock) throw new IllegalArgumentException("Quantité invalide");
    }
}
