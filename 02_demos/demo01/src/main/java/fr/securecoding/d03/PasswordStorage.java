package fr.securecoding.d03;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class PasswordStorage {
    static String sha256(String value) throws NoSuchAlgorithmException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
    }

    public static void main(String[] args) throws NoSuchAlgorithmException {
        String password = "Compte-fictif-2027!";
        String wrong = "Mot-de-passe-incorrect";
        System.out.println("[Stockage en clair — données fictives]");
        System.out.println("Alice : " + password);
        System.out.println("Bob   : " + password);
        System.out.println("\n[SHA-256 simple — inadapté aux mots de passe]");
        System.out.println("Alice : " + sha256(password));
        System.out.println("Bob   : " + sha256(password));
        System.out.println("Empreintes identiques : " + sha256(password).equals(sha256(password)));
        // Le sel aléatoire et le coût de calcul limitent les attaques hors ligne.
        // Le coût doit être ajusté au matériel ; bcrypt est limité à 72 octets.
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        String alice = encoder.encode(password);
        String bob = encoder.encode(password);
        System.out.println("\n[bcrypt — coût 12]");
        System.out.println("Alice : " + alice);
        System.out.println("Bob   : " + bob);
        System.out.println("Empreintes identiques : " + alice.equals(bob));
        System.out.println("Mot de passe correct (Alice) : " + encoder.matches(password, alice));
        System.out.println("Mot de passe correct (Bob)   : " + encoder.matches(password, bob));
        System.out.println("Mot de passe incorrect       : " + encoder.matches(wrong, alice));
    }
}
