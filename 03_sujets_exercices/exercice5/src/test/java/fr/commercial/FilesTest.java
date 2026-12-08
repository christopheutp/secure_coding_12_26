package fr.commercial;

import fr.commercial.service.InvoiceFiles;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.*;
import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class FilesTest {
    @TempDir
    Path temp;

    @Test
    void normalSaveAndRead() throws Exception {
        var f = new InvoiceFiles(temp.toString());
        f.save("F1.txt", "Facture 1");
        assertEquals("Facture 1", f.read("F1.txt"));
    }

    @Test
    void traversalRejected() throws Exception {
        var f = new InvoiceFiles(temp.toString());
        assertThrows(IllegalArgumentException.class, () -> f.read("../interne.txt"));
    }

    @Test
    void absolutePathRejected() throws Exception {
        var f = new InvoiceFiles(temp.toString());
        assertThrows(IllegalArgumentException.class, () -> f.read(temp.resolve("interne.txt").toString()));
    }

    @Test
    void existingInvoicePreserved() throws Exception {
        var f = new InvoiceFiles(temp.toString());
        f.save("F1.txt", "Original");
        assertThrows(FileAlreadyExistsException.class, () -> f.save("F1.txt", "Modifié"));
        assertEquals("Original", f.read("F1.txt"));
    }

    @Test
    void invalidSaveName() throws Exception {
        var f = new InvoiceFiles(temp.toString());
        assertThrows(IllegalArgumentException.class, () -> f.save("../interne.txt", "Autre"));
    }

    @Test
    void previewLimitAccepted() throws Exception {
        var f = new InvoiceFiles(temp.toString());
        assertEquals(InvoiceFiles.LIMIT, f.preview(new ByteArrayInputStream(new byte[InvoiceFiles.LIMIT])).length());
    }

    @Test
    void previewTooLarge() throws Exception {
        var f = new InvoiceFiles(temp.toString());
        assertThrows(IllegalArgumentException.class, () -> f.preview(new ByteArrayInputStream(new byte[InvoiceFiles.LIMIT + 1])));
    }

    @Test
    void streamClosedWhenReadingFails() throws Exception {
        var f = new InvoiceFiles(temp.toString());
        class Broken extends InputStream {
            boolean closed;

            public int read() throws IOException {
                throw new IOException("Lecture impossible");
            }

            public void close() {
                closed = true;
            }
        }
        var input = new Broken();
        assertThrows(IOException.class, () -> f.preview(input));
        assertTrue(input.closed);
    }

    @Test
    void streamClosedOnSuccess() throws Exception {
        var f = new InvoiceFiles(temp.toString());
        class Tracked extends ByteArrayInputStream {
            boolean closed;

            Tracked() {
                super(new byte[]{65});
            }

            public void close() {
                closed = true;
            }
        }
        var input = new Tracked();
        assertEquals("A", f.preview(input));
        assertTrue(input.closed);
    }
}
