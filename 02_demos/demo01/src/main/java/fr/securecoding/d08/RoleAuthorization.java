package fr.securecoding.d08;

import java.util.Objects;

/*
 * Deux chaînes de caractères peuvent contenir le même rôle sans être
 * le même objet Java. Comparer les objets plutôt que leur contenu
 * peut donc refuser un accès pourtant légitime.
 * Lorsqu'on compare deux chaînes de caractères avec ==, Java vérifie s'il s'agit du même objet, et non si elles contiennent le même texte.
 * Il faut donc utiliser equals() pour comparer leur contenu, afin d'éviter notamment des erreurs de contrôle d'accès.
 */
public final class RoleAuthorization {

    static boolean referenceCheck(String role) {

        // Pour des objets String, == vérifie s'il s'agit du même objet
        // en mémoire, et non si les caractères sont identiques.
        return role == "ADMIN";
    }

    static boolean valueCheck(String role) {

        // Objects.equals() compare le contenu des chaînes et accepte
        // une valeur null sans provoquer de NullPointerException.
        return Objects.equals("ADMIN", role);
    }

    public static void main(String[] args) {

        System.out.println("Objectif : réserver une fonction au rôle ADMIN.");


        // =====================================================
        // 1. COMPARAISON AVEC UNE CHAÎNE LITTÉRALE
        // =====================================================

        // Java partage les chaînes littérales identiques.
        // Ici, == fonctionne car le même objet String est utilisé.
        show("1. Rôle littéral ADMIN", "ADMIN", true);


        // =====================================================
        // 2. COMPARAISON AVEC UNE CHAÎNE CRÉÉE À L'EXÉCUTION
        // =====================================================

        // new String crée un objet distinct contenant les mêmes caractères.
        // Cela simule une valeur obtenue depuis une source externe de confiance.
        String externalRole = new String(
                new char[]{'A', 'D', 'M', 'I', 'N'});

        show("2. Rôle ADMIN provenant d'une source externe", externalRole, true);


        // =====================================================
        // 3. VÉRIFICATION D'UN RÔLE NON AUTORISÉ
        // =====================================================

        // Un utilisateur non administrateur doit rester refusé.
        show("3. Rôle utilisateur", "USER", false);


        // =====================================================
        // 4. VÉRIFICATION D'UN RÔLE ABSENT
        // =====================================================

        // L'absence de rôle ne doit jamais accorder un accès.
        show("4. Rôle absent", null, false);


        System.out.println("\nBILAN : comparer le contenu des chaînes avec equals(),");
        System.out.println("et non leur identité avec ==.");
        System.out.println("Le rôle doit provenir d'une identité authentifiée et fiable.");
    }

    private static void show(String label, String role, boolean expected) {

        System.out.println("\n=== " + label + " ===");
        System.out.println("Valeur du rôle : " + role);
        System.out.println("Accès attendu : " + decision(expected));

        boolean byReference = referenceCheck(role);
        boolean byValue = valueCheck(role);

        System.out.println("Comparaison avec == : " + decision(byReference));
        System.out.println("Comparaison avec equals() : " + decision(byValue));

        if (byReference != expected && byValue == expected) {

            System.out.println("ERREUR avec == : accès légitime refusé.");
            System.out.println("Les objets sont distincts, mais leur contenu est identique.");
            System.out.println("equals() applique correctement la règle d'accès.");

        } else if (byReference == expected && byValue == expected) {

            System.out.println("Les deux comparaisons donnent ici le résultat attendu.");

        } else {

            System.out.println("Résultat inattendu : vérifier la règle d'accès.");
        }
    }

    private static String decision(boolean allowed) {
        return allowed ? "AUTORISÉ" : "REFUSÉ";
    }
}