package fr.stockmanager.comparaison;

public final class ProductVulnerable {
    private final String sku;

    public ProductVulnerable(String sku) {
        this.sku = sku;
    }

    public String sku() {
        return sku;
    }
    // Sans equals/hashCode, deux instances différentes restent distinctes dans un HashSet.
}
