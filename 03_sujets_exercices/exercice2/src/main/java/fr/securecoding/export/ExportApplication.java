package fr.securecoding.export;

public final class ExportApplication {
    public static void main(String[] args) {
        var policy = new ExportPolicy();
        System.out.println("=== Portail d'export documentaire ===");
        System.out.printf("Référence saisie : [%s]%n", "  DOC-104  ");
        System.out.printf("Référence traitée : [%s]%n", policy.normalizeReference("  DOC-104  "));
        System.out.printf("Révisions identiques [2, 4] / [2, 4] : %s%n", policy.sameRevision(new int[]{2, 4}, new int[]{2, 4}));
        System.out.printf("Révisions différentes [2, 4] / [2, 5] : %s%n", policy.sameRevision(new int[]{2, 4}, new int[]{2, 5}));
        System.out.printf("Propriétaire actif : %s%n", decision(policy.canExport(true, true, false)));
        System.out.printf("Responsable actif : %s%n", decision(policy.canExport(true, false, true)));
        System.out.printf("Responsable suspendu : %s%n", decision(policy.canExport(false, false, true)));
        System.out.printf("Tiers actif : %s%n", decision(policy.canExport(true, false, false)));
    }

    private static String decision(boolean allowed) {
        return allowed ? "AUTORISÉ" : "REFUSÉ";
    }
}
