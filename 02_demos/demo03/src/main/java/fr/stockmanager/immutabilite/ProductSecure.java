package fr.stockmanager.immutabilite;

// Un record dont les composants sont immuables ne permet pas de modifier son prix.
public record ProductSecure(int price) {
    public ProductSecure {
        if (price <= 0) throw new IllegalArgumentException("Prix invalide");
    }
}
