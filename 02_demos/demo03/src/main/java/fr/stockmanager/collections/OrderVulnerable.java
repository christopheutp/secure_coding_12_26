package fr.stockmanager.collections;

import java.util.List;

public final class OrderVulnerable {
    private final List<String> products;

    public OrderVulnerable(List<String> products) {

        this.products = products;
    }

    public List<String> products() {
        return products;
    }
}
