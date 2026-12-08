package fr.commercial.model;

import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class OrderDraft {
    private final List<OrderLine> lines;
    // Encapsulation
    //public int discount;
    private int discount;

    public OrderDraft(List<OrderLine> lines) {
        // Collections
        this.lines = List.copyOf(lines);
    }

    public List<OrderLine> lines() {

        return List.copyOf(lines);
    }

    public int discount() {
        return discount;
    }

    public void setDiscount(int value) {
        if (value < 0 || value > 30) throw new IllegalArgumentException("Remise invalide");
        discount = value;
    }
}
