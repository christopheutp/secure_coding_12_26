package fr.stockmanager.encapsulation;

public final class StockVulnerable {
    // Un appelant peut contourner la méthode remove en écrivant directement dans ce champ.
    public int quantity = 10;
    public void remove(int amount) {
        if (amount <= 0 || amount > quantity) throw new IllegalArgumentException("Quantité invalide");
        quantity -= amount;
    }
    public int quantity() {
        return quantity;
    }
}
