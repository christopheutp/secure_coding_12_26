package fr.stockmanager.etatstatique;

import java.util.ArrayList;
import java.util.List;

public final class CartVulnerable {
    // static partage la même liste entre tous les paniers, même si la référence est final.
    private static final List<String> products = new ArrayList<>();

    public void add(String product) {
        products.add(product);
    }

    public List<String> products() {
        return List.copyOf(products);
    }
}
