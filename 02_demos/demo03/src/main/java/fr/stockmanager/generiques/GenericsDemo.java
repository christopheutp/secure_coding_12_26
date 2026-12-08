package fr.stockmanager.generiques;

import java.util.ArrayList;
import java.util.List;

/**
 * Une liste sans type précis accepte un entier à la place d'une référence texte, puis échoue pendant le traitement. Les
 * génériques empêchent cette insertion dès la compilation.
 */
public class GenericsDemo {
    public static void main(String[] args) {
        List<?> vulnerable = loadVulnerable();
        System.out.println("Problème : liste importée = " + vulnerable);
        try {
            for (Object value : vulnerable) {
                System.out.println("Référence traitée : " + ((String) value).toLowerCase());
            }
        } catch (ClassCastException e) {
            System.out.println("Import interrompu : un entier n'est pas une référence texte.");
        }
        List<String> secure = loadSecure();
        System.out.println("Correction : références valides = " + secure);
    }

    // Une liste brute ne contrôle pas le type. Supprimer un warning ne corrige rien.
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static List loadVulnerable() {
        List products = new ArrayList();
        products.add("SKU-42");
        products.add(42);
        return products;
    }

    private static List<String> loadSecure() {
        List<String> products = new ArrayList<>();
        products.add("SKU-42");
        // products.add(42); // Interdit : seuls les String sont acceptés.
        return products;
    }
}
