package fr.stockmanager.encapsulation;

public final class StockSecure {
    private int quantity = 10;
    public void remove(int amount) {
        // Vérifier avant toute mutation préserve l'invariant : le stock ne devient jamais négatif.
        if (amount <= 0 || amount > quantity) throw new IllegalArgumentException("Quantité invalide");
        quantity -= amount;
    }
    public int quantity() {
        return quantity;
    }
}
