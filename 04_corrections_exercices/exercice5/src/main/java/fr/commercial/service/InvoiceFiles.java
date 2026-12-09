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
        // Demo Path / chemin
        // le fichier se trouve reelement dans le dossier facture
        Path file = folder.resolve(name).toRealPath();
        if(!file.startsWith(folder.toRealPath())) throw  new IllegalArgumentException("Fichier Interdit");
        return Files.readString(file, StandardCharsets.UTF_8);
    }
    public void save(String name,String text) throws IOException {
        Path file = folder.resolve(name).normalize();
        if (!file.getParent().equals(folder) || !name.matches("[a-zA-Z0-9-]+\\.txt")) throw new IllegalArgumentException("Nom invalide");
        // Ecrasement
        Files.writeString(file,text,StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW);
    }
    public String preview(InputStream input) throws IOException {
//        String text = readPreview(input);
//        input.close();
//        return text;
        // demo flux try with ressources
        try (input){
            return readPreview(input);
        }
    }
    private String readPreview(InputStream input) throws IOException {
        // limitation de taille
        //byte[] bytes = input.readAllBytes();
        byte[] bytes = input.readNBytes(LIMIT + 1);
        if (bytes.length > LIMIT) throw new IllegalArgumentException("Fichier trop volumineux");
        return new String(bytes,StandardCharsets.UTF_8);
    }
}
