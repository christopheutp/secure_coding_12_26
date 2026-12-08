package fr.stockmanager.heritage;

/** Une sous-classe peut supprimer la vérification d'une remise et produire un prix négatif. Une méthode final interdit de redéfinir ce contrôle. */
public class DiscountDemo {
    public static void main(String[] args) {
        // La sous-classe remplace la validation par une méthode vide.
        DiscountVulnerable vulnerable = new DiscountVulnerable() {
            @Override
            public void validate(int percent) {
                // Aucun contrôle : la limite de 30 % disparaît.
            }
        };
        DiscountSecure secure = new DiscountSecure();
        System.out.println("Prix de départ : 100 ; remise normale : 20 %.");
        System.out.println("Prix normal : " + vulnerable.apply(100, 20) + " / " + secure.apply(100, 20));
        System.out.println("\nProblème : remise de 150 % acceptée, prix = " + vulnerable.apply(100, 150));

        // Une sous-classe de DiscountSecure ne peut pas redéfinir validate :
        // class CustomDiscount extends DiscountSecure {
        //     @Override public void validate(int percent) { }
        // }
        System.out.println("Correction : validate est final, sa redéfinition est interdite.");
        try {
            secure.apply(100, 150);
        } catch (IllegalArgumentException e) {
            System.out.println("Remise refusée : " + e.getMessage());
        }
        System.out.println("Prix avec remise légitime : " + secure.apply(100, 20));
    }
}
