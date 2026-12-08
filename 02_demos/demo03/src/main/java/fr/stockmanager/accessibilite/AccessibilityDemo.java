package fr.stockmanager.accessibilite;

/** Un éditeur de prix public permet de contourner la validation et de fixer un prix négatif.
 *  Le rendre privé impose de passer par la méthode contrôlée. */
public class AccessibilityDemo {
    public static void main(String[] args) {
        CatalogVulnerable vulnerable = new CatalogVulnerable();
        System.out.println("=== Problème : éditeur interne public ===");
        System.out.println("Prix initial : " + vulnerable.price());
        vulnerable.updatePrice(120);
        System.out.println("Prix valide accepté : " + vulnerable.price());
        // L'éditeur public contourne le contrôle de updatePrice.
        vulnerable.new PriceEditor().setPrice(-50);
        System.out.println("Prix après accès direct : " + vulnerable.price());

        CatalogSecure secure = new CatalogSecure();
        System.out.println("\n=== Correction : éditeur interne privé ===");
        secure.updatePrice(120);
        System.out.println("Prix valide accepté : " + secure.price());
        // Interdit à la compilation : PriceEditor est privé.
        // secure.new PriceEditor().setPrice(-50);
        System.out.println("L'accès direct à l'éditeur privé est interdit par Java.");
        try {
            secure.updatePrice(-50);
        } catch (IllegalArgumentException e) {
            System.out.println("Prix négatif refusé : " + e.getMessage());
        }
        System.out.println("Prix conservé : " + secure.price());
    }
}
