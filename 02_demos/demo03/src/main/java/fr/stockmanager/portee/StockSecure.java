package fr.stockmanager.portee;

public final class StockSecure {
    private int quantity = 10;
    public void receive(int amount) {
        // Modifier explicitement l'état de l'objet, sans variable locale homonyme.
        this.quantity += amount;
    }
    public int quantity() {
        return quantity;
    }
}
