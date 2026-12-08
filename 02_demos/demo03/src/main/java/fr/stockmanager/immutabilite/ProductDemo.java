package fr.stockmanager.immutabilite;

import java.util.List;

/**
 * Une liste non modifiable ne protège pas les objets modifiables qu'elle contient : le prix d'une commande peut changer
 * après validation. Conserver une valeur immuable préserve le prix convenu.
 */
public class ProductDemo {
    public static void main(String[] args) {
        ProductVulnerable product = new ProductVulnerable(100);
        List<ProductVulnerable> vulnerable = List.of(product);
        List<ProductSecure> secure = List.of(new ProductSecure(product.price()));
        System.out.println("Prix convenu lors de la commande : 100");

        // Le produit du catalogue reste modifiable après la vente.
        product.setPrice(1);
        System.out.println("Nouveau prix catalogue : " + product.price());
        System.out.println("Problème : prix commandé = " + vulnerable.getFirst().price());
        System.out.println("Correction : prix commandé = " + secure.getFirst().price());
        // Le record conserve un int immuable ; aucun setter ne permet de changer ce prix.
    }
}
