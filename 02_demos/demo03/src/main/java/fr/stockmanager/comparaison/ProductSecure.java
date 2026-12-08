package fr.stockmanager.comparaison;

import java.util.Objects;

public final class ProductSecure {
    private final String sku;

    public ProductSecure(String sku) {
        this.sku = Objects.requireNonNull(sku);
    }

    public String sku() {
        return sku;
    }

    // Le SKU immuable identifie le produit ; equals et hashCode utilisent le même critère.
    @Override
    public boolean equals(Object other) {
        return other instanceof ProductSecure product && sku.equals(product.sku);
    }

    @Override
    public int hashCode() {
        return sku.hashCode();
    }
}
