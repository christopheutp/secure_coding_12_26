package fr.securecoding.export;

import java.lang.reflect.Array;
import java.util.Arrays;

public final class ExportPolicy {
    public String normalizeReference(String reference) {
        // Q1
        return reference.strip();
    }

    public boolean sameRevision(int[] expected, int[] received) {
        // Q2 comparer les elements en non l'identite du tableau
        return Arrays.equals(expected, received);
    }

    public boolean canExport(boolean active, boolean owner, boolean supervisor) {
        // Q3 un compte actif et requis quel que soit le role
        return active && (owner || supervisor);
    }
}
