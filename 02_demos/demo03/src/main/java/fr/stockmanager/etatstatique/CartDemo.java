package fr.stockmanager.etatstatique;

/** Un panier stocké dans un champ static est partagé par tous les clients. Un champ d'instance sépare les achats de chaque client. */
public class CartDemo {
    public static void main(String[] args) {
        CartVulnerable aliceVulnerable = new CartVulnerable();
        CartVulnerable bobVulnerable = new CartVulnerable();
        CartSecure aliceSecure = new CartSecure();
        CartSecure bobSecure = new CartSecure();
        System.out.println("Alice ajoute un clavier. Bob n'ajoute rien.");
        aliceVulnerable.add("Clavier");
        aliceSecure.add("Clavier");
        System.out.println("Problème : panier de Bob = " + bobVulnerable.products());
        System.out.println("Correction : panier de Bob = " + bobSecure.products());

        System.out.println("\nBob ajoute une souris.");
        bobVulnerable.add("Souris");
        bobSecure.add("Souris");
        System.out.println("Problème : panier d'Alice = " + aliceVulnerable.products());
        System.out.println("Correction : panier d'Alice = " + aliceSecure.products());
        System.out.println("Correction : panier de Bob = " + bobSecure.products());
    }
}
