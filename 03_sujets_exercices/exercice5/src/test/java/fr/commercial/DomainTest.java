package fr.commercial;

import fr.commercial.model.*;
import fr.commercial.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import java.math.BigDecimal;
import java.lang.reflect.Modifier;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class DomainTest {
    private final Billing billing = new Billing();
    private final Rules rules = new Rules();

    private OrderLine line() {
        return new OrderLine("P01", "Clavier", new BigDecimal("19.95"), 1);
    }

    private OrderDraft draft() {
        return new OrderDraft(new ArrayList<>(List.of(line())));
    }

    @Test
    void discountIsPrivate() throws Exception {
        assertTrue(Modifier.isPrivate(OrderDraft.class.getDeclaredField("discount").getModifiers()));
    }

    @Test
    void inputListCannotChangeOrder() {
        var source = new ArrayList<>(List.of(line()));
        var d = new OrderDraft(source);
        source.clear();
        assertEquals(1, d.lines().size());
    }

    @Test
    void getterCannotChangeOrder() {
        var d = draft();
        try {
            d.lines().clear();
        } catch (UnsupportedOperationException accepted) {
        }
        assertEquals(1, d.lines().size());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 31, 100})
    void invalidDiscount(int value) {
        assertThrows(IllegalArgumentException.class, () -> draft().setDiscount(value));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 15, 30})
    void validDiscount(int value) {
        var d = draft();
        d.setDiscount(value);
        assertEquals(value, d.discount());
    }

    @Test
    void quoteKeepsPrice() {
        var q = new Quote(new Product("P01", "Clavier", new BigDecimal("19.95"), 10, true), 2);
        q.refreshCatalog(new Product("P01", "Clavier", new BigDecimal("30.00"), 10, true));
        assertEquals(new BigDecimal("19.95"), q.line().unitPrice());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.10", "19.95", "49.90"})
    void exactPrice(String value) {
        assertEquals(0, new BigDecimal(value).compareTo(billing.parsePrice(value)));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1, 2147483648L, 4294967297L})
    void invalidConversion(long value) {
        assertThrows(IllegalArgumentException.class, () -> billing.packageCount(value));
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 20, 2147483647L})
    void validConversion(long value) {
        assertEquals(value, billing.packageCount(value));
    }

    @Test
    void overflow() {
        assertThrows(ArithmeticException.class, () -> billing.shipmentGrams(1000, 3000000));
    }

    @Test
    void normalWeightCalculation() {
        assertEquals(3000, billing.shipmentGrams(1000, 3));
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 0, -1, 501})
    void invalidWeight(double value) {
        assertThrows(IllegalArgumentException.class, () -> billing.weight(value));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 10, 500})
    void validWeight(double value) {
        assertEquals(value, billing.weight(value));
    }

    @Test
    void invoiceRounding() {
        var d = draft();
        d.setDiscount(15);
        assertEquals(new BigDecimal("20.35"), billing.total(d));
    }

    @Test
    void invoiceWithoutDiscount() {
        assertEquals(new BigDecimal("23.94"), billing.total(draft()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "0", "100001", "1.001"})
    void invalidPrice(String value) {
        assertThrows(IllegalArgumentException.class, () -> rules.product("P10", "Produit", new BigDecimal(value), 1));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 100001})
    void invalidStock(int stock) {
        assertThrows(IllegalArgumentException.class, () -> rules.product("P10", "Produit", BigDecimal.ONE, stock));
    }

    @Test
    void invalidCode() {
        assertThrows(IllegalArgumentException.class, () -> rules.product("P 10", "Produit", BigDecimal.ONE, 1));
    }

    @Test
    void validProduct() {
        assertDoesNotThrow(() -> rules.product("P10", "Produit", new BigDecimal("19.95"), 10));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 11})
    void invalidQuantity(int count) {
        assertThrows(IllegalArgumentException.class, () -> rules.quantity(count, 10));
    }

    @Test
    void validQuantity() {
        assertDoesNotThrow(() -> rules.quantity(10, 10));
    }
}
