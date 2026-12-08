package fr.traitements.conversion;

/**
 * Convertir un nombre vers un type plus petit peut changer sa valeur.
 * Vérifier les limites du type de destination évite d'enregistrer un nombre incorrect.
 */
public class ConversionDemo {
    public static void main(String[] args) {
        System.out.println("=== Export du nombre d'opérations dans un byte signé ===");
        System.out.println("Intervalle byte : " + Byte.MIN_VALUE + " à " + Byte.MAX_VALUE);
        System.out.println("Nombre 100 : " + exportVulnerable(100) + " / " + exportSecure(100));
        System.out.println("Nombre 128, vulnérable : " + exportVulnerable(128));
        try {
            exportSecure(128);
        } catch (ArithmeticException e) {
            System.out.println("Corrigé : " + e.getMessage());
        }

        System.out.println("\n=== Conversion d'un montant long vers int ===");
        long amount = 3_000_000_000L;
        System.out.println("Montant initial : " + amount);
        System.out.println("Vulnérable : " + amountVulnerable(amount));
        try {
            amountSecure(amount);
        } catch (ArithmeticException e) {
            System.out.println("Corrigé : montant hors des limites de int.");
        }
        System.out.println("Montant ordinaire : " + amountVulnerable(1000) + " / " + amountSecure(1000));
    }

    static byte exportVulnerable(int count) {
        return (byte) count;
    }

    static byte exportSecure(int count) {
        // Le cast ne vérifie pas lui-même que le nombre tient dans un byte.
        if (count < Byte.MIN_VALUE || count > Byte.MAX_VALUE) {
            throw new ArithmeticException("Nombre hors des limites de byte.");
        }
        return (byte) count;
    }

    static int amountVulnerable(long amount) {
        return (int) amount;
    }

    static int amountSecure(long amount) {
        return Math.toIntExact(amount);
    }
}
