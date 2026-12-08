package fr.traitements.validation;

/**
 * NaN signifie qu'un calcul ne produit pas de nombre, par exemple 0.0 / 0.0.
 * On ne peut pas détecter NaN avec == ; il faut utiliser Double.isNaN().
 */
public class AmountValidationDemo {
    public static void main(String[] args) {
        double result = 0.0 / 0.0;
        System.out.println("=== Détecter un résultat qui n'est pas un nombre ===");
        System.out.println("0.0 / 0.0 = " + result);
        System.out.println("Vulnérable (== Double.NaN) : " + isNaNVulnerable(result));
        System.out.println("Corrigé (Double.isNaN) : " + isNaNSecure(result));

        System.out.println("\n=== Virement : montant strictement positif, maximum 5000 euros ===");
        for (double amount : new double[]{250, 8000, -100, Double.NaN, Double.POSITIVE_INFINITY}) {
            System.out.println("Montant : " + amount
                    + " ; vulnérable : " + (validateVulnerable(amount) ? "accepté" : "refusé")
                    + " ; corrigé : " + (validateSecure(amount) ? "accepté" : "refusé"));
        }
    }

    static boolean isNaNVulnerable(double value) {
        return value == Double.NaN; // Toujours faux, même si value est NaN.
    }

    static boolean isNaNSecure(double value) {
        return Double.isNaN(value);
    }

    static boolean validateVulnerable(double amount) {
        // Les deux comparaisons sont fausses pour NaN : le montant est accepté à tort.
        return !(amount <= 0 || amount > 5000);
    }

    static boolean validateSecure(double amount) {
        // isFinite refuse NaN et les deux infinis avant le contrôle des limites.
        return Double.isFinite(amount) && !(amount <= 0 || amount > 5000);
    }
}
