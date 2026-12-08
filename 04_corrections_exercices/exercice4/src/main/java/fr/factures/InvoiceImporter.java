package fr.factures;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class InvoiceImporter {
    public static final int MAX_BYTES = 4096;
    private final InvoiceCalculator calculator = new InvoiceCalculator();

    public byte[] readUpload(InputStream input) throws IOException {
        // Limiter la taille des donnees lue et garantir la fermeture
        // voir demo taille et flux
        //return input.readAllBytes();
        try (input){
            byte[] bytes = input.readNBytes(MAX_BYTES + 1);
            if(bytes.length > MAX_BYTES) throw new IllegalArgumentException("Import trop volumineux");
            return bytes;
        }
    }

    public int readDeclaredQuantity(InputStream input) throws IOException {
        // demo taille et flux
//        int quantity = Integer.parseInt(new String(input.readAllBytes(), StandardCharsets.UTF_8).strip());
//        input.close();
//        return quantity;
        try (input){
            byte[] bytes = input.readNBytes(MAX_BYTES + 1);
            if(bytes.length > MAX_BYTES) throw new IllegalArgumentException("Import trop volumineux");
            return calculator.importQuantity(Long.parseLong(new String(bytes, StandardCharsets.UTF_8).strip()));
        }
    }
}
