package fr.factures;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class InvoiceImporter {
    public static final int MAX_BYTES = 4096;
    private final InvoiceCalculator calculator = new InvoiceCalculator();

    public byte[] readUpload(InputStream input) throws IOException {
        return input.readAllBytes();
    }

    public int readDeclaredQuantity(InputStream input) throws IOException {
        int quantity = Integer.parseInt(new String(input.readAllBytes(), StandardCharsets.UTF_8).strip());
        input.close();
        return quantity;
    }
}
