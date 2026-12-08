package fr.stockmanager.memoire;

import java.util.ArrayList;
import java.util.List;

/**
 * Un import dont la quantité de produits n'est pas contrôlée
 * peut consommer une quantité excessive de mémoire.
 * Limiter cette quantité avant de créer les objets réduit
 * le risque de saturation.
 */
public class MemoryDemo {

    public static void main(String[] args) {

        System.out.println("=== Import normal de 50 produits ===");

        System.out.println("Version vulnérable : "
                + importVulnerable(50).size() + " produits importés.");

        System.out.println("Version corrigée : "
                + importSecure(50).size() + " produits importés.");


        System.out.println("\n=== Import excessif de 10 000 produits ===");

        // Aucun contrôle : le programme crée les 10 000 produits
        // alors que la limite métier est de 100 produits par import.
        System.out.println("Version vulnérable : "
                + importVulnerable(10000).size() + " produits importés.");

        // La quantité est contrôlée avant de créer les produits.
        try {
            importSecure(10000);
        } catch (IllegalArgumentException e) {
            System.out.println("Version corrigée : " + e.getMessage());
        }
    }

    public static List<String> importVulnerable(int quantity) {

        List<String> products = new ArrayList<>();

        // La quantité reçue détermine directement le nombre
        // d'objets créés et conservés en mémoire.
        for (int i = 0; i < quantity; i++) {
            products.add("SKU-" + i);
        }

        return products;
    }

    public static List<String> importSecure(int quantity) {

        // La limite est vérifiée avant toute création de produits.
        if (quantity < 0 || quantity > 100) {
            throw new IllegalArgumentException(
                    "Import refusé : 100 produits maximum.");
        }

        List<String> products = new ArrayList<>();

        for (int i = 0; i < quantity; i++) {
            products.add("SKU-" + i);
        }

        return products;
    }
}