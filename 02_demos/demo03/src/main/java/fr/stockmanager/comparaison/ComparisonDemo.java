package fr.stockmanager.comparaison;

import java.util.HashSet;

/**
 * Deux objets représentant le même produit peuvent créer des doublons si leur égalité métier n'est pas définie. equals
 * et hashCode fondés sur la référence du produit évitent ces doublons.
 */
public class ComparisonDemo {
    public static void main(String[] args) {
        HashSet<ProductVulnerable> vulnerable = new HashSet<>();
        HashSet<ProductSecure> secure = new HashSet<>();
        vulnerable.add(new ProductVulnerable("SKU-42"));
        vulnerable.add(new ProductVulnerable("SKU-42"));
        secure.add(new ProductSecure("SKU-42"));
        secure.add(new ProductSecure("SKU-42"));
        System.out.println("Deux objets distincts représentent la même référence SKU-42.");
        System.out.println("Problème : " + vulnerable.size() + " produits enregistrés.");
        System.out.println("Correction : " + secure.size() + " produit enregistré.");
        secure.add(new ProductSecure("SKU-43"));
        System.out.println("Une autre référence est acceptée : " + secure.size() + " produits.");

        // Deux packages peuvent contenir des classes portant le même nom simple.
        Object value = new fr.stockmanager.comparaison.catalog.Product();
        System.out.println("\nContrôle du type par son nom :");
        System.out.println("Problème : nom Product reconnu = " + value.getClass().getSimpleName().equals("Product"));
        System.out.println("Correction : type attendu reconnu = " + (value.getClass() == fr.stockmanager.comparaison.imports.Product.class));
        System.out.println("Le produit du catalogue n'est pas du type attendu pour l'import.");
    }
}
