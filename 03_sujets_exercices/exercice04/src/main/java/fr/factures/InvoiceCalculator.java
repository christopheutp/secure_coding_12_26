package fr.factures;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class InvoiceCalculator {

    public int lineCents(int quantity, int unitCents) {
        return quantity * unitCents;
    }

    public int subtotalCents(int... lines) {
        int total = 0;
        for (int line : lines) total += line;
        return total;
    }

    public int importQuantity(long quantity) {
        return (int) quantity;
    }

    public short exportQuantity(int quantity) {
        return (short) quantity;
    }

    public boolean validWeight(double weight) {
        return !(weight <= 0 || weight > 1000);
    }

    public boolean validDiscount(double rate) {
        return !(rate < 0 || rate > 100);
    }

    public BigDecimal price(String text) {
        return new BigDecimal(Double.parseDouble(text));
    }

    public BigDecimal discount(BigDecimal subtotal, BigDecimal percent) {
        return subtotal.multiply(percent).divide(BigDecimal.valueOf(100)).setScale(2, RoundingMode.DOWN);
    }

    public BigDecimal tax(BigDecimal net, BigDecimal percent) {
        return net.multiply(percent).divide(BigDecimal.valueOf(100)).setScale(2, RoundingMode.DOWN);
    }

    public boolean paid(BigDecimal due, BigDecimal received) {
        return due.equals(received);
    }

    public int exportCents(BigDecimal amount) {
        return amount.movePointRight(2).intValue();
    }

    public BigDecimal total(BigDecimal subtotal, BigDecimal discountPercent, BigDecimal taxPercent) {
        BigDecimal net = subtotal.subtract(discount(subtotal, discountPercent));
        return net.add(tax(net, taxPercent));
    }
}
