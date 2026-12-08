package fr.factures;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceTest {
    @TempDir
    Path temp;
    Path root;
    InvoiceStore store;
    final InvoiceCalculator c = new InvoiceCalculator();
    final InvoiceImporter importer = new InvoiceImporter();

    @BeforeEach
    void setup() throws IOException {
        root = Files.createDirectory(temp.resolve("client"));
        store = new InvoiceStore(root);
    }

    static BigDecimal b(String value) {
        return new BigDecimal(value);
    }

    static Tracked tracked(String value) {
        return new Tracked(value.getBytes(StandardCharsets.UTF_8));
    }

    // Mesure la quantité réellement lue et mémorise la fermeture du flux.
    static class Tracked extends InputStream {
        private final ByteArrayInputStream source;
        int count;
        boolean closed;

        Tracked(byte[] data) {
            source = new ByteArrayInputStream(data);
        }

        @Override
        public int read() throws IOException {
            int value = source.read();
            if (value >= 0) count++;
            return value;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int n = source.read(b, off, len);
            if (n > 0) count += n;
            return n;
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    @Test
    void lineNormal() throws Exception {
        assertEquals(5970, c.lineCents(3, 1990));
    }

    @Test
    void lineFree() throws Exception {
        assertEquals(0, c.lineCents(2, 0));
    }

    @Test
    void lineOverflow() throws Exception {
        assertThrows(ArithmeticException.class, () -> c.lineCents(50000, 50000));
    }

    @Test
    void lineZero() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> c.lineCents(0, 100));
    }

    @Test
    void lineNegative() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> c.lineCents(1, -1));
    }

    @Test
    void subtotalNormal() throws Exception {
        assertEquals(600, c.subtotalCents(100, 200, 300));
    }

    @Test
    void subtotalEmpty() throws Exception {
        assertEquals(0, c.subtotalCents());
    }

    @Test
    void subtotalOverflow() throws Exception {
        assertThrows(ArithmeticException.class, () -> c.subtotalCents(Integer.MAX_VALUE, 1));
    }

    @Test
    void subtotalNegative() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> c.subtotalCents(100, -1));
    }

    @Test
    void importNormal() throws Exception {
        assertEquals(42, c.importQuantity(42L));
    }

    @Test
    void importMax() throws Exception {
        assertEquals(Integer.MAX_VALUE, c.importQuantity(Integer.MAX_VALUE));
    }

    @Test
    void importOverflow() throws Exception {
        assertThrows(ArithmeticException.class, () -> c.importQuantity(4294967297L));
    }

    @Test
    void importZero() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> c.importQuantity(0));
    }

    @Test
    void exportNormal() throws Exception {
        assertEquals(123, c.exportQuantity(123));
    }

    @Test
    void exportMax() throws Exception {
        assertEquals(32767, c.exportQuantity(32767));
    }

    @Test
    void exportOverflow() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> c.exportQuantity(32768));
    }

    @Test
    void exportNegative() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> c.exportQuantity(-1));
    }

    @Test
    void weightNormal() throws Exception {
        assertTrue(c.validWeight(12.5));
    }

    @Test
    void weightMax() throws Exception {
        assertTrue(c.validWeight(1000));
    }

    @Test
    void weightOutside() throws Exception {
        assertFalse(c.validWeight(1001));
        assertFalse(c.validWeight(0));
    }

    @Test
    void weightNaN() throws Exception {
        assertFalse(c.validWeight(Double.NaN));
    }

    @Test
    void weightInfinity() throws Exception {
        assertFalse(c.validWeight(Double.POSITIVE_INFINITY));
        assertFalse(c.validWeight(Double.NEGATIVE_INFINITY));
    }

    @Test
    void discountLimits() throws Exception {
        assertTrue(c.validDiscount(0));
        assertTrue(c.validDiscount(100));
        assertFalse(c.validDiscount(-1));
    }

    @Test
    void discountNaN() throws Exception {
        assertFalse(c.validDiscount(Double.NaN));
    }

    @Test
    void discountInfinity() throws Exception {
        assertFalse(c.validDiscount(Double.POSITIVE_INFINITY));
    }

    @Test
    void priceExact() throws Exception {
        assertEquals(b("0.10"), c.price("0.10"));
    }

    @Test
    void priceNegative() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> c.price("-1.25"));
    }

    @Test
    void priceInvalid() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> c.price("NaN"));
    }

    @Test
    void discountExact() throws Exception {
        assertEquals(b("2.00"), c.discount(b("20"), b("10")));
    }

    @Test
    void discountHalf() throws Exception {
        assertEquals(b("0.11"), c.discount(b("1.05"), b("10")));
    }

    @Test
    void taxHalf() throws Exception {
        assertEquals(b("0.11"), c.tax(b("0.525"), b("20")));
    }

    @Test
    void total() throws Exception {
        assertEquals(b("64.48"), c.total(b("59.70"), b("10"), b("20")));
    }

    @Test
    void paidEqual() throws Exception {
        assertTrue(c.paid(b("19.90"), b("19.900")));
    }

    @Test
    void paidDifferent() throws Exception {
        assertFalse(c.paid(b("19.90"), b("19.91")));
    }

    @Test
    void exportCentsNormal() throws Exception {
        assertEquals(1990, c.exportCents(b("19.90")));
    }

    @Test
    void exportCentsFraction() throws Exception {
        assertThrows(ArithmeticException.class, () -> c.exportCents(b("0.001")));
    }

    @Test
    void exportCentsOverflow() throws Exception {
        assertThrows(ArithmeticException.class, () -> c.exportCents(b("21474836.48")));
    }

    @Test
    void readNormal() throws Exception {
        Files.writeString(root.resolve("F1.txt"), "facture");
        assertEquals("facture", store.read("F1.txt"));
    }

    @Test
    void readTraversal() throws Exception {
        Files.writeString(temp.resolve("secret.txt"), "secret");
        assertThrows(IllegalArgumentException.class, () -> store.read("../secret.txt"));
    }

    @Test
    void readAbsolute() throws Exception {
        Path secret = Files.writeString(temp.resolve("secret.txt"), "secret");
        assertThrows(IllegalArgumentException.class, () -> store.read(secret.toString()));
    }

    @Test
    void saveNormal() throws Exception {
        assertEquals("facture", Files.readString(store.save("F2.txt", "facture")));
    }

    @Test
    void saveExisting() throws Exception {
        Path file = Files.writeString(root.resolve("F2.txt"), "original");
        assertThrows(FileAlreadyExistsException.class, () -> store.save("F2.txt", "nouveau"));
        assertEquals("original", Files.readString(file));
    }

    @Test
    void saveTraversal() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> store.save("../autre.txt", "facture"));
        assertFalse(Files.exists(temp.resolve("autre.txt")));
    }

    @Test
    void saveAbsolute() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> store.save(temp.resolve("autre.txt").toString(), "facture"));
    }

    @Test
    void saveSubdirectory() throws Exception {
        Files.createDirectory(root.resolve("sub"));
        assertThrows(IllegalArgumentException.class, () -> store.save("sub/F.txt", "facture"));
    }

    @Test
    void uploadNormal() throws Exception {
        Tracked input = new Tracked(new byte[]{1, 2, 3});
        assertArrayEquals(new byte[]{1, 2, 3}, importer.readUpload(input));
        assertTrue(input.closed);
    }

    @Test
    void uploadLimit() throws Exception {
        Tracked input = new Tracked(new byte[4096]);
        assertEquals(4096, importer.readUpload(input).length);
        assertTrue(input.closed);
    }

    @Test
    void uploadOversize() throws Exception {
        Tracked input = new Tracked(new byte[10000]);
        assertThrows(IllegalArgumentException.class, () -> importer.readUpload(input));
        assertTrue(input.closed);
        assertTrue(input.count <= 4097);
    }

    @Test
    void quantityNormal() throws Exception {
        Tracked input = tracked("42");
        assertEquals(42, importer.readDeclaredQuantity(input));
        assertTrue(input.closed);
    }

    @Test
    void quantityInvalid() throws Exception {
        Tracked input = tracked("inconnue");
        assertThrows(IllegalArgumentException.class, () -> importer.readDeclaredQuantity(input));
        assertTrue(input.closed);
    }

    @Test
    void quantityZero() throws Exception {
        Tracked input = tracked("0");
        assertThrows(IllegalArgumentException.class, () -> importer.readDeclaredQuantity(input));
        assertTrue(input.closed);
    }

    @Test
    void quantityOverflow() throws Exception {
        Tracked input = tracked("4294967297");
        assertThrows(ArithmeticException.class, () -> importer.readDeclaredQuantity(input));
        assertTrue(input.closed);
    }

    @Test
    void quantityOversize() throws Exception {
        Tracked input = tracked(" ".repeat(5000) + "42");
        assertThrows(IllegalArgumentException.class, () -> importer.readDeclaredQuantity(input));
        assertTrue(input.closed);
        assertTrue(input.count <= 4097);
    }

    @Test
    void uploadIoFailure() throws Exception {
        Tracked input = new Tracked(new byte[0]) {
            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                throw new IOException("Lecture impossible");
            }
        };
        assertThrows(IOException.class, () -> importer.readUpload(input));
        assertTrue(input.closed);
    }
}
