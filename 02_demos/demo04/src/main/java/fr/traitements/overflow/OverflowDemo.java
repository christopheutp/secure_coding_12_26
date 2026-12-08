package fr.traitements.overflow;

/**
 * Un calcul sur un int peut dépasser sa capacité et produire un montant faux.
 * Les méthodes Math...Exact déclenchent une exception au lieu de renvoyer ce montant.
 */
public class OverflowDemo {
    public static void main(String[] args) {
        System.out.println("=== Dépôt normal (en centimes) ===");
        System.out.println("Vulnérable : " + depositVulnerable(1000, 500));
        System.out.println("Corrigé : " + depositSecure(1000, 500));

        int balance = 2_000_000_000;
        int deposit = 500_000_000;
        System.out.println("\n=== Dépôt dépassant la capacité de int ===");
        System.out.println("Solde : " + balance + " ; dépôt : " + deposit);
        System.out.println("Maximum int : " + Integer.MAX_VALUE);
        System.out.println("Solde attendu : 2500000000 centimes");
        System.out.println("Vulnérable : " + depositVulnerable(balance, deposit));
        try {
            depositSecure(balance, deposit);
        } catch (ArithmeticException e) {
            System.out.println("Corrigé : dépassement détecté, dépôt refusé.");
        }

        System.out.println("\n=== Frais de 150000 centimes sur 20000 opérations ===");
        System.out.println("Montant attendu : 3000000000 centimes");
        System.out.println("Vulnérable : " + feesVulnerable(150000, 20000));
        try {
            feesSecure(150000, 20000);
        } catch (ArithmeticException e) {
            System.out.println("Corrigé : dépassement détecté, calcul refusé.");
        }
        System.out.println("Frais ordinaires (2 x 100) : "
                + feesVulnerable(100, 2) + " / " + feesSecure(100, 2));

        System.out.println("\n=== Débit dépassant la limite basse de int ===");
        System.out.println("Solde : -2000000000 ; débit : 500000000");
        System.out.println("Vulnérable : " + debitVulnerable(-2_000_000_000, 500_000_000));
        try {
            debitSecure(-2_000_000_000, 500_000_000);
        } catch (ArithmeticException e) {
            System.out.println("Corrigé : dépassement détecté, débit refusé.");
        }
        System.out.println("Débit ordinaire (1000 - 500) : "
                + debitVulnerable(1000, 500) + " / " + debitSecure(1000, 500));
    }

    // int est limité à une plage de valeurs : le résultat peut déborder.
    static int depositVulnerable(int balance, int amount) {
        return balance + amount;
    }

    // addExact vérifie que la somme est représentable dans un int.
    static int depositSecure(int balance, int amount) {
        return Math.addExact(balance, amount);
    }

    static int feesVulnerable(int unitFee, int quantity) {
        return unitFee * quantity;
    }

    static int feesSecure(int unitFee, int quantity) {
        return Math.multiplyExact(unitFee, quantity);
    }

    static int debitVulnerable(int balance, int amount) {
        return balance - amount;
    }

    static int debitSecure(int balance, int amount) {
        return Math.subtractExact(balance, amount);
    }
}
