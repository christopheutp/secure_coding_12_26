package fr.stockmanager.portee;

public final class StockVulnerable {
    private int quantity = 10;
    public void receive(int amount) {
        // Cette variable locale masque l'attribut : la livraison ne change pas le stock réel.
        int quantity = this.quantity;
        quantity += amount;
    }
    public int quantity() {
        return quantity;
    }
}
