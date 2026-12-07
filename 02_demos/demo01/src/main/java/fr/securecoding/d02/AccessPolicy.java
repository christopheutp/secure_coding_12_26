package fr.securecoding.d02;

import java.io.IOException;

public final class AccessPolicy {
    @FunctionalInterface
    interface PermissionStore {
        boolean mayRead(String user) throws IOException;
    }

    static boolean failOpen(PermissionStore store, String user) {
        try {
            return store.mayRead(user);
        } catch (IOException e) {
            // Une panne ne constitue pas une autorisation.
            return true;
        }
    }

    static boolean failClosed(PermissionStore store, String user) {
        try {
            return store.mayRead(user);
        } catch (IOException e) {
            return false;
        }
    }

    public static void main(String[] args) {
        PermissionStore available = user -> "alice".equals(user);
        PermissionStore unavailable = user -> {
            throw new IOException("Service indisponible");
        };
        System.out.println("Ressource privée : relevé de compte fictif");
        show("Alice, service disponible", available, "alice");
        show("Bob, service disponible", available, "bob");
        show("Bob, service indisponible", unavailable, "bob");
    }

    private static void show(String scenario, PermissionStore store, String user) {
        System.out.println("\n" + scenario);
        System.out.println("Fail open   : " + result(failOpen(store, user)));
        System.out.println("Fail closed : " + result(failClosed(store, user)));
    }

    private static String result(boolean allowed) {
        return allowed ? "AUTORISÉ — relevé fictif : 250 EUR" : "REFUSÉ — aucune donnée divulguée";
    }
}
