package fr.commercial.service;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
@Service
public class InvoiceFiles {
    private final Path folder;
    public static final int LIMIT = 8192;
    public InvoiceFiles(@Value("${shop.files}") String base) throws IOException {
        folder = Path.of(base).toAbsolutePath().normalize().resolve("factures");
        Files.createDirectories(folder);
        // Le dossier est réservé à l'application ; aucun lien symbolique n'est créé.
        Path privateNote = folder.getParent().resolve("interne.txt");
        if (!Files.exists(privateNote)) Files.writeString(privateNote,"Note interne fictive");
    }
    public Path folder() { return folder; }
    public String read(String name) throws IOException {
        Path file = folder.resolve(name);
        return Files.readString(file, StandardCharsets.UTF_8);
    }
    public void save(String name,String text) throws IOException {
        Path file = folder.resolve(name).normalize();
        if (!file.getParent().equals(folder) || !name.matches("[a-zA-Z0-9-]+\\.txt")) throw new IllegalArgumentException("Nom invalide");
        Files.writeString(file,text,StandardCharsets.UTF_8);
    }
    public String preview(InputStream input) throws IOException {
        String text = readPreview(input);
        input.close();
        return text;
    }
    private String readPreview(InputStream input) throws IOException {
        byte[] bytes = input.readAllBytes();
        return new String(bytes,StandardCharsets.UTF_8);
    }
}
