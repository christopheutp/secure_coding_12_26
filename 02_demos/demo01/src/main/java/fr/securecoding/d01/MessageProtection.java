package fr.securecoding.d01;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;

public final class MessageProtection {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final HexFormat HEX = HexFormat.of();

    public static void main(String[] args) throws GeneralSecurityException {

        byte[] message = "Virement: 100 EUR".getBytes(StandardCharsets.UTF_8);
        byte[] modified = "Virement: 900 EUR".getBytes(StandardCharsets.UTF_8);

        System.out.println("Message initial : " + text(message));


        // Base64 change la représentation des données, pas leur confidentialité.
        // Le texte original peut être retrouvé sans aucune clé.

        System.out.println("\n[Encodage Base64]");

        String encoded = Base64.getEncoder().encodeToString(message);

        System.out.println("Encodé : " + encoded);
        System.out.println("Décodé sans clé : "
                + text(Base64.getDecoder().decode(encoded)));


        // SHA-256 produit une empreinte de 256 bits à partir d'un message.
        // Le hachage ne permet pas de retrouver directement le message original.

        System.out.println("\n[Empreinte SHA-256]");

        byte[] digest = digest(message);

        System.out.println("Original : " + HEX.formatHex(digest));
        System.out.println("Modifié  : " + HEX.formatHex(digest(modified)));

        // Comparer les empreintes détecte une modification
        // si l'empreinte de référence est fiable.

        System.out.println("Empreinte initiale valide après modification : "
                + MessageDigest.isEqual(digest, digest(modified)));

        // Le hachage seul n'authentifie pas le message :
        // n'importe qui peut recalculer une empreinte sans clé secrète.

        System.out.println("Une empreinte recalculée sur le message modifié "
                + "serait valide pour ce message.");


        // AES est un algorithme symétrique :
        // la même clé secrète chiffre et déchiffre le message.

        System.out.println("\n[Chiffrement authentifié AES-GCM]");

        // Génération d'une clé AES aléatoire de 256 bits.

        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);

        SecretKey key = generator.generateKey();

        // Le nonce est une valeur utilisée une seule fois par chiffrement.
        // Il permet de chiffrer plusieurs fois un même message
        // avec la même clé sans obtenir systématiquement le même résultat.
        // Il est public, mais doit rester unique pour une clé donnée.

        byte[] nonce = new byte[12];
        RANDOM.nextBytes(nonce);

        // Le chiffrement AES-GCM produit un texte chiffré accompagné
        // d'un tag d'authentification permettant de détecter une altération.

        byte[] encrypted = crypt(Cipher.ENCRYPT_MODE, key, nonce, message);

        System.out.println("Nonce : " + HEX.formatHex(nonce));
        System.out.println("Chiffré + tag : " + HEX.formatHex(encrypted));

        // Le déchiffrement utilise la même clé secrète et le même nonce.
        // GCM vérifie automatiquement le tag avant de restituer le message.

        byte[] decrypted = crypt(Cipher.DECRYPT_MODE, key, nonce, encrypted);

        System.out.println("Déchiffré : " + text(decrypted));

        if (!Arrays.equals(message, decrypted)) {
            throw new IllegalStateException("Déchiffrement incorrect");
        }

        // L'opérateur XOR inverse un bit du premier octet chiffré.
        // Cette modification simule une altération des données en transit.

        encrypted[0] ^= 1;

        try {
            crypt(Cipher.DECRYPT_MODE, key, nonce, encrypted);

            throw new IllegalStateException("Altération non détectée");

        } catch (AEADBadTagException expected) {

            // Cette exception confirme que la vérification du tag a échoué.
            // Le message altéré n'est donc pas restitué.

            System.out.println("Chiffré modifié : REJETÉ (tag invalide)");
        }


        // HMAC combine une fonction de hachage et une clé secrète.
        // Il vérifie l'intégrité et l'authenticité du message,
        // sans masquer son contenu.

        System.out.println("\n[Authentification HMAC-SHA-256]");

        // Génération d'une clé dédiée au calcul du HMAC,
        // indépendante de la clé utilisée pour le chiffrement AES.

        KeyGenerator macKeys = KeyGenerator.getInstance("HmacSHA256");
        SecretKey macKey = macKeys.generateKey();

        // Le MAC est le code d'authentification obtenu à partir
        // du message et de la clé secrète.

        byte[] tag = mac(macKey, message);

        System.out.println("MAC : " + HEX.formatHex(tag));

        // Le destinataire recalcule le MAC avec la même clé secrète.
        // Une différence indique que le message ou son MAC a été altéré,
        // ou qu'une clé incorrecte a été utilisée.

        System.out.println("Message original authentifié : "
                + MessageDigest.isEqual(tag, mac(macKey, message)));

        System.out.println("Message modifié authentifié : "
                + MessageDigest.isEqual(tag, mac(macKey, modified)));
    }

    static byte[] digest(byte[] data) throws GeneralSecurityException {

        // MessageDigest applique la fonction de hachage SHA-256.
        // Aucune clé secrète n'est nécessaire.

        return MessageDigest.getInstance("SHA-256").digest(data);
    }

    static byte[] crypt(int mode, SecretKey key, byte[] nonce, byte[] data)
            throws GeneralSecurityException {

        // AES : algorithme de chiffrement symétrique.
        // GCM : mode de fonctionnement protégeant confidentialité et intégrité.
        // NoPadding : aucun remplissage préalable des données n'est nécessaire.

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        // GCMParameterSpec configure un tag d'authentification
        // de 128 bits ainsi que le nonce utilisé pour le chiffrement.

        cipher.init(mode, key, new GCMParameterSpec(128, nonce));

        // En chiffrement, doFinal retourne le chiffré suivi du tag.
        // En déchiffrement, doFinal vérifie le tag et restitue
        // le message uniquement si cette vérification réussit.

        return cipher.doFinal(data);
    }

    static byte[] mac(SecretKey key, byte[] data)
            throws GeneralSecurityException {

        // HmacSHA256 utilise SHA-256 dans un mécanisme
        // d'authentification reposant sur une clé secrète partagée.

        Mac mac = Mac.getInstance("HmacSHA256");

        mac.init(key);

        return mac.doFinal(data);
    }

    private static String text(byte[] bytes) {

        return new String(bytes, StandardCharsets.UTF_8);
    }
}