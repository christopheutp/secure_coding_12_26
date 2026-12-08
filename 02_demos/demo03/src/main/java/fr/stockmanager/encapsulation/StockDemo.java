package fr.stockmanager.encapsulation;

/** Un champ public permet de rendre un stock négatif malgré les contrôles métier.
 * Un champ privé impose de passer par une opération qui vérifie la quantité avant de la modifier. */
public class StockDemo {
    public static void main(String[] args) {
        StockVulnerable vulnerable = new StockVulnerable();
        StockSecure secure = new StockSecure();
        vulnerable.remove(3);
        secure.remove(3);
        System.out.println("Retrait normal de 3 sur 10 : " + vulnerable.quantity() + " / " + secure.quantity());

        System.out.println("\nProblème : retrait direct de 15 articles sur un stock de 7.");
        vulnerable.quantity -= 15;
        System.out.println("Stock devenu négatif : " + vulnerable.quantity());

        System.out.println("\nCorrection : champ privé et retrait contrôlé.");
        // secure.quantity -= 15; // Interdit : le champ est privé.
        try {
            secure.remove(15);
        } catch (IllegalArgumentException e) {
            System.out.println("Retrait refusé : " + e.getMessage());
        }
        System.out.println("Stock conservé : " + secure.quantity());
    }
}
