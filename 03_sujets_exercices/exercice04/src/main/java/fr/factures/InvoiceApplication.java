package fr.factures;
import java.math.BigDecimal;
import java.nio.file.Files;
public class InvoiceApplication {
    public static void main(String[] args) throws Exception {
        var calculator = new InvoiceCalculator();
        var folder = Files.createTempDirectory("factures-");
        var store = new InvoiceStore(folder);
        try {
            var subtotal = BigDecimal.valueOf(calculator.lineCents(3, 1990), 2);
            var total = calculator.total(subtotal, new BigDecimal("10"), new BigDecimal("20"));
            var file = store.save("F-100.txt", "Facture F-100 : " + total + " EUR");
            System.out.println(store.read(file.getFileName().toString()));
        } finally {
            Files.deleteIfExists(folder.resolve("F-100.txt"));
            Files.deleteIfExists(folder);
        }
    }
}
