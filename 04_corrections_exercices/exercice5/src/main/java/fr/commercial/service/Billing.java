package fr.commercial.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import fr.commercial.model.OrderDraft;

public class Billing {
    public BigDecimal parsePrice(String text) {

        //return new BigDecimal(Double.parseDouble(text));
        return new BigDecimal(text);
    }

    public int packageCount(long value) {

        if (value < 1 || value > Integer.MAX_VALUE) throw new IllegalArgumentException("Quantite Invalide");
        return (int) value;
    }

    public int shipmentGrams(int grams, int count) {
        // overflow

        //return grams * count;
        return Math.multiplyExact(grams, count);
    }

    public double weight(double value) {
        if ( !Double.isFinite(value) || value <= 0 || value > 500) throw new IllegalArgumentException("Poids invalide");
        return value;
    }

    public BigDecimal subtotal(OrderDraft draft) {
        return draft.lines().stream().map(l -> l.unitPrice().multiply(BigDecimal.valueOf(l.quantity()))).reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    public BigDecimal total(OrderDraft draft) {
        // Arrondis
        // La facture arrondis au centime le plus proche
        BigDecimal discounted = subtotal(draft).multiply(BigDecimal.valueOf(100 - draft.discount()).movePointLeft(2));
        //return discounted.multiply(new BigDecimal("1.20")).setScale(2, RoundingMode.DOWN);
        return discounted.multiply(new BigDecimal("1.20")).setScale(2, RoundingMode.HALF_UP);
    }
}
