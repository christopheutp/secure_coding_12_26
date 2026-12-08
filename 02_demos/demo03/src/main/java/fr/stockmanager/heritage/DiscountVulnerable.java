package fr.stockmanager.heritage;

public class DiscountVulnerable {
    protected void validate(int percent) {
        if (percent < 0 || percent > 30) throw new IllegalArgumentException("Remise invalide");
    }
    public final int apply(int price, int percent) {
        validate(percent);
        return price - price * percent / 100;
    }
}
