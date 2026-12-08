package fr.stockmanager.portee;

/** Une variable locale du même nom qu'un attribut peut masquer le stock réel.
 * Modifier explicitement l'attribut et limiter la portée des variables évite de perdre une livraison. */
public class ScopeDemo {
    public static void main(String[] args) {
        StockVulnerable vulnerable = new StockVulnerable();
        StockSecure secure = new StockSecure();
        System.out.println("Stock initial : 10 ; livraison : 5 ; attendu : 15");
        vulnerable.receive(5);
        System.out.println("Problème : stock réel = " + vulnerable.quantity());
        secure.receive(5);
        System.out.println("Correction : stock réel = " + secure.quantity());


    }
}
