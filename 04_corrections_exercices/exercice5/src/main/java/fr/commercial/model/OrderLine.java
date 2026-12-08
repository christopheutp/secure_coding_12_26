package fr.commercial.model;

import java.math.BigDecimal;

public record OrderLine(String code, String name, BigDecimal unitPrice, int quantity) {
}
