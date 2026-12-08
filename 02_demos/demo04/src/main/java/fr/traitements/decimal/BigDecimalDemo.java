package fr.traitements.decimal;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Certains prix décimaux ne peuvent pas être stockés exactement dans un double.
 * BigDecimal construit à partir du texte conserve leur valeur exacte et permet
 * de choisir comment arrondir un montant au centime.
 */
public class BigDecimalDemo {
    public static void main(String[] args) {
        // 0,1 possède une infinité de chiffres en binaire, comme 1/3 en décimal.
        // Un double ne peut en conserver qu'un nombre limité : il arrondit la valeur.
        System.out.println("1 euro moins 7 fois 10 centimes :");
        System.out.println("double : " + (1.0 - 7 * 0.1));
        System.out.println("BigDecimal : " + new BigDecimal("1.00")
                .subtract(new BigDecimal("0.10").multiply(BigDecimal.valueOf(7))));

        // Construire BigDecimal depuis un double conserve son approximation.
        System.out.println("\nPrix 0,10 : depuis double = " + new BigDecimal(0.1));
        System.out.println("Depuis texte = " + new BigDecimal("0.10"));

        // equals compare aussi le nombre de décimales ; compareTo compare les valeurs.
        BigDecimal a = new BigDecimal("19.90"), b = new BigDecimal("19.900");
        System.out.println("\nMême prix ? equals : " + a.equals(b));
        System.out.println("Même prix ? compareTo : " + (a.compareTo(b) == 0));

        // Une demi-unité de centime doit être arrondie selon la règle de facturation.
        BigDecimal tax = new BigDecimal("0.105");
        System.out.println("\nTaxe de 0,105 euro :");
        System.out.println("Arrondi vers zéro : " + tax.setScale(2, RoundingMode.DOWN));
        System.out.println("Arrondi au plus proche, moitié vers le haut : "
                + tax.setScale(2, RoundingMode.HALF_UP));
    }
}
