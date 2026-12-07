package fr.expenses;

import java.math.BigDecimal;

public record ExpenseReport(long id, String owner, String description, BigDecimal amount) {}
