package fr.stockmanager.heritage;

public class DiscountSecure {
    // final interdit de remplacer ce contrôle dans une sous-classe.
    protected final void validate(int percent) {
        if (percent < 0 || percent > 30) throw new IllegalArgumentException("Remise invalide");
    }
    public final int apply(int price, int percent) {
        validate(percent);
        return price - price * percent / 100;
    }
}
