package fr.stockmanager.accessibilite;

public final class CatalogVulnerable {
    private int price = 100;
    public int price() {
        return price;
    }
    // Ce composant interne ne devrait pas faire partie de l'API publique.
    public class PriceEditor {
        public void setPrice(int value) {
            price = value;
        }
    }
    public void updatePrice(int value) {
        if (value <= 0) throw new IllegalArgumentException("Prix invalide");
        new PriceEditor().setPrice(value);
    }
}
