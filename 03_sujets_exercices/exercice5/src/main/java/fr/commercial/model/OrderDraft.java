package fr.commercial.model;

import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class OrderDraft {
    private final List<OrderLine> lines;
    public int discount;

    public OrderDraft(List<OrderLine> lines) {
        this.lines = lines;
    }

    public List<OrderLine> lines() {
        return lines;
    }

    public int discount() {
        return discount;
    }

    public void setDiscount(int value) {
        discount = value;
    }
}
