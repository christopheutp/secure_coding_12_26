package fr.stockmanager.etatstatique;

import java.util.ArrayList;
import java.util.List;

public final class CartSecure {
    // Chaque instance possède sa propre liste ; final protège uniquement la référence.
    private final List<String> products = new ArrayList<>();

    public void add(String product) {
        products.add(product);
    }

    public List<String> products() {
        return List.copyOf(products);
    }
}
