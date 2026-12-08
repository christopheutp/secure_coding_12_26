package fr.stockmanager.accessibilite;

public final class CatalogSecure {
    private int price = 100;
    public int price() {
        return price;
    }
    // Seule la classe englobante peut utiliser cet outil interne.
    private class PriceEditor {
        private void setPrice(int value) {
            price = value;
        }
    }
    public void updatePrice(int value) {
        if (value <= 0) throw new IllegalArgumentException("Prix invalide");
        new PriceEditor().setPrice(value);
    }
}
