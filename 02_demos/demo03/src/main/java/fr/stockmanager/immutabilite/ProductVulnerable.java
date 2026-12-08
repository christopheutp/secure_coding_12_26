package fr.stockmanager.immutabilite;

public final class ProductVulnerable {
    private int price;

    public ProductVulnerable(int price) {
        this.price = price;
    }

    public int price() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }
}
