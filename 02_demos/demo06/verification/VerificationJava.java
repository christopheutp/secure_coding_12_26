package fr.securelab;

public class VerificationJava {
    static int checks;

    static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        checks++;
        System.out.println("OK — " + label);
    }

    public static void main(String[] args) throws Exception {
        for (boolean c : new boolean[]{false, true}) {
            check(Xxe.executer(c, false).sortie().equals("Bonjour"), "XML normal " + c);
            check(XPathInjection.executer(c, false).sortie().equals("[alpha]"), "XPath normal " + c);
            check(Ssrf.executer(c, false).sortie().equals("CONTENU_PUBLIC"), "SSRF normal " + c);
            check(Exceptions.executer(c, false).sortie().contains("true"), "Écriture normale " + c);
            check(Journalisation.executer(c, false).sortie().contains("AUTH_SUCCESS"), "Log normal " + c);
        }
        check(Xxe.executer(false, true).sortie().equals("CONFIDENTIEL_FICTIF_42"), "XXE lecture réelle");
        check(Xxe.executer(true, true).status() == 400, "XXE refus");
        check(XPathInjection.executer(false, true).sortie().equals("[alpha, beta]"), "XPath filtre modifié");
        check(XPathInjection.executer(true, true).sortie().equals("[]"), "XPath variable");
        check(Ssrf.executer(false, true).sortie().equals("INFORMATION_INTERNE_FICTIVE"), "SSRF appel réel");
        Resultat refus = Ssrf.executer(true, true);
        check(refus.status() == 403 && refus.constat().endsWith(": 0"), "SSRF refus sans requête cible");
        check(Exceptions.executer(false, true).sortie().contains("false"), "Faux succès");
        try {
            Exceptions.executer(true, true);
            throw new AssertionError("Exception non propagée");
        } catch (Exceptions.EcritureImpossible e) {
            check(!e.fichierCree(), "Échec propagé et fichier absent");
        }
        String bad = Journalisation.executer(false, true).sortie(), good = Journalisation.executer(true, true).sortie();
        check(bad.contains("TOKEN_FICTIF_42") && bad.contains("\nINFO AUTH_SUCCESS user=admin") && !bad.contains("AUTH_DENIED"), "Log vulnérable");
        check(!good.contains("TOKEN_FICTIF_42") && !good.contains("\nINFO AUTH_SUCCESS user=admin") && good.contains("WARNING AUTH_DENIED"), "Log corrigé");
        System.out.println(checks + " vérifications réussies.");
    }
}
