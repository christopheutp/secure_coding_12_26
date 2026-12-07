package fr.expenses;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class ExpenseRepository {
    private final List<ExpenseReport> reports = List.of(
            new ExpenseReport(101, "lea", "Déplacement à Lille", new BigDecimal("48.50")),
            new ExpenseReport(102, "nicolas", "Hébergement à Lyon", new BigDecimal("125.00")));

    public Optional<ExpenseReport> findById(long id) {
        return reports.stream().filter(report -> report.id() == id).findFirst();
    }

    public List<ExpenseReport> findByOwner(String owner) {
        return reports.stream().filter(report -> report.owner().equals(owner)).toList();
    }

    public List<ExpenseReport> findAll() {
        return reports;
    }
}
