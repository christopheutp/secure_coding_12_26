package fr.billetterie;

public class Erreur extends RuntimeException {
    private final int statut;
    private final String code;

    public Erreur(int statut, String code) {
        super(code);
        this.statut = statut;
        this.code = code;
    }

    public int statut() {
        return statut;
    }

    public String code() {
        return code;
    }

    public static Erreur invalide() {
        return new Erreur(400, "DONNEES_INVALIDES");
    }

    public static Erreur interdit() {
        return new Erreur(403, "ACCES_REFUSE");
    }

    public static Erreur absent() {
        return new Erreur(404, "RESSOURCE_ABSENTE");
    }

    public static Erreur conflit(String code) {
        return new Erreur(409, code);
    }
}
