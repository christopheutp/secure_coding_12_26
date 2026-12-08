package fr.stockmanager.collections;

import java.util.List;
public final class OrderSecure {
    private final List<String> products;
    public OrderSecure(List<String> products) {
        // Copier à l'entrée empêche le propriétaire de la liste de modifier la commande.
        this.products = List.copyOf(products);
    }
    public List<String> products() {
        // La liste est déjà non modifiable et ses éléments String sont immuables.
        return products;
    }
}
