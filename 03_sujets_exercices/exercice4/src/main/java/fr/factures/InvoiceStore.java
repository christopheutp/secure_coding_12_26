package fr.factures;

import java.io.IOException;
import java.nio.file.*;

public class InvoiceStore {
    private final Path root;
    public InvoiceStore(Path root) { this.root = root; }

    public String read(String name) throws IOException {
        // Vérifier que le fichier se trouve réellement dans le dossier autorisé.
        Path file = root.resolve(name).toRealPath();
        if (!file.startsWith(root.toRealPath()) || !Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Facture hors du dossier autorisé");
        }
        return Files.readString(file);
    }

    public Path save(String name, String content) throws IOException {
        // Refuser les chemins hors dossier et créer le fichier sans écraser un fichier existant.
        Path relative = Path.of(name);
        if (relative.isAbsolute() || relative.getNameCount() != 1 || name.equals(".") || name.equals("..")) {
            throw new IllegalArgumentException("Nom de facture invalide");
        }
        Path file = root.resolve(relative);
        Files.writeString(file, content, StandardOpenOption.CREATE_NEW);
        return file;
    }
}
