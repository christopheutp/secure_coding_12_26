package fr.stockmanager.collections;

import java.util.ArrayList;
import java.util.List;

/**
 * Une commande peut être modifiée par la liste fournie au constructeur ou retournée par un getter. Une copie non
 * modifiable protège la liste ; ses éléments doivent aussi être immuables.
 */
public class OrderDemo {
    public static void main(String[] args) {
        List<String> original = new ArrayList<>(List.of("Clavier", "Souris", "Écran"));
        OrderVulnerable vulnerable = new OrderVulnerable(original);
        OrderSecure secure = new OrderSecure(original);
        System.out.println("Commande initiale : " + original);

        System.out.println("\nSuppression du clavier dans la liste d'origine.");
        original.remove("Clavier");
        System.out.println("Problème : commande modifiée = " + vulnerable.products());
        System.out.println("Correction : commande conservée = " + secure.products());

        System.out.println("\nTentative de vider la commande depuis le getter.");
        vulnerable.products().clear();
        System.out.println("Problème : commande vidée = " + vulnerable.products());
        try {
            secure.products().clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("Correction : la liste retournée est non modifiable.");
        }
        System.out.println("Commande conservée : " + secure.products());
    }
}
