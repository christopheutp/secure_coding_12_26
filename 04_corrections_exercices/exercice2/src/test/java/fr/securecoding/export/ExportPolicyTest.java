package fr.securecoding.export;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExportPolicyTest {
    private final ExportPolicy policy = new ExportPolicy();

    @Test
    void removesOuterWhitespace() {
        assertEquals("DOC-104", policy.normalizeReference("  DOC-104  "));
    }

    @Test
    void preservesCanonicalReference() {
        assertEquals("DOC-104", policy.normalizeReference("DOC-104"));
    }

    @Test
    void acceptsIdenticalRevisions() {
        assertTrue(policy.sameRevision(new int[]{2, 4}, new int[]{2, 4}));
    }

    @Test
    void rejectsDifferentRevisions() {
        assertFalse(policy.sameRevision(new int[]{2, 4}, new int[]{2, 5}));
    }

    @Test
    void rejectsDifferentLengths() {
        assertFalse(policy.sameRevision(new int[]{2, 4}, new int[]{2}));
    }

    @Test
    void acceptsActiveOwner() {
        assertTrue(policy.canExport(true, true, false));
    }

    @Test
    void acceptsActiveSupervisor() {
        assertTrue(policy.canExport(true, false, true));
    }

    @Test
    void rejectsSuspendedSupervisor() {
        assertFalse(policy.canExport(false, false, true));
    }

    @Test
    void rejectsSuspendedOwner() {
        assertFalse(policy.canExport(false, true, false));
    }

    @Test
    void rejectsActiveThirdParty() {
        assertFalse(policy.canExport(true, false, false));
    }
}
