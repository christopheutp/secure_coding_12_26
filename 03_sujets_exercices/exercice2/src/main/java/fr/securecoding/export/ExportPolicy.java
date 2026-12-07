package fr.securecoding.export;

public final class ExportPolicy {
    public String normalizeReference(String reference) {
        reference.strip();
        return reference;
    }

    public boolean sameRevision(int[] expected, int[] received) {
        return expected.equals(received);
    }

    public boolean canExport(boolean active, boolean owner, boolean supervisor) {
        return active && owner || supervisor;
    }
}
