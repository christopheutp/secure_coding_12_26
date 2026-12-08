package fr.factures;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class InvoiceCalculator {

    public int lineCents(int quantity, int unitCents) {
        // demo overflow
        //return quantity * unitCents;
        if  (unitCents < 0 || quantity <= 0 ) throw new IllegalArgumentException("Invalid quantity");
        // declenche une exception si le resultat depasse la capacite de int
        return Math.multiplyExact(quantity, unitCents);
    }

    public int subtotalCents(int... lines) {
        // demo overlow
        int total = 0;
//        for (int line : lines) total += line;
//        return total;
        for (int line : lines) {
            if (line < 0) throw new IllegalArgumentException("Invalid line");
            total = Math.addExact(total, line);

        }
        return total;
    }

    public int importQuantity(long quantity) {
        // demo conversion
        //return (int) quantity;
        if (quantity <= 0) throw new IllegalArgumentException("Invalid quantity");
        return Math.toIntExact(quantity);
    }

    public short exportQuantity(int quantity) {
        // demo conversion
        if (quantity <1 || quantity > Short.MAX_VALUE) throw new IllegalArgumentException("Invalid quantity");
        return (short) quantity;
    }

    public boolean validWeight(double weight) {
        // demo validation
        //return !(weight <= 0 || weight > 1000);
        return Double.isFinite(weight) && weight > 0 && weight <= 1000;
    }

    public boolean validDiscount(double rate) {
        // demo validation
       //return !(rate < 0 || rate > 100);
        return Double.isFinite(rate) && rate >= 0 && rate <= 100;
    }

    public BigDecimal price(String text) {
        // demo decimal

        //return new BigDecimal(Double.parseDouble(text));
        BigDecimal value = new BigDecimal(text);
        if (value.signum() < 0) throw new IllegalArgumentException("Invalid price");
        return value;

    }

    public BigDecimal discount(BigDecimal subtotal, BigDecimal percent) {
        // demo decimal

        //return subtotal.multiply(percent).divide(BigDecimal.valueOf(100)).setScale(2, RoundingMode.DOWN);
        return subtotal.multiply(percent).movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal tax(BigDecimal net, BigDecimal percent) {
        // demo decimal
        //return net.multiply(percent).divide(BigDecimal.valueOf(100)).setScale(2, RoundingMode.DOWN);
        return net.multiply(percent).movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean paid(BigDecimal due, BigDecimal received) {
        // demo decimal

        //return due.equals(received);
        return due.compareTo(received) == 0;
    }

    public int exportCents(BigDecimal amount) {

        //return amount.movePointRight(2).intValue();
        return amount.movePointRight(2).intValueExact();
    }

    public BigDecimal total(BigDecimal subtotal, BigDecimal discountPercent, BigDecimal taxPercent) {
        BigDecimal net = subtotal.subtract(discount(subtotal, discountPercent));
        return net.add(tax(net, taxPercent));
    }
}
