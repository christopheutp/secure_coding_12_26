package fr.location;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.lang.reflect.Modifier;

class ImportTest extends RentalFixture {
    @Test
    void normalImportWorks() throws Exception {
        Agency a = agency();
        a.importVehicles("AB-", 50);
        assertEquals(50, a.vehicles().size());
    }

    @Test
    void maximumImportWorks() throws Exception {
        Agency a = agency();
        a.importVehicles("AB-", 100);
        assertEquals(100, a.vehicles().size());
    }

    @Test
    void largeImportIsRejected() throws Exception {
        Agency a = agency();
        assertThrows(IllegalArgumentException.class, () -> a.importVehicles("AB-", 101));
        assertTrue(a.vehicles().isEmpty());
    }

    @Test
    void negativeImportIsRejected() throws Exception {
        Agency a = agency();
        assertThrows(IllegalArgumentException.class, () -> a.importVehicles("AB-", -1));
    }

    @Test
    void duplicateImportIsAtomic() throws Exception {
        Agency a = agency();
        a.registerVehicle(new Vehicle("AB-1", "Clio", 50));
        assertThrows(IllegalArgumentException.class, () -> a.importVehicles("AB-", 3));
        assertEquals(1, a.vehicles().size());
    }

    @Test
    void validRowsAreParsed() throws Exception {
        List<?> result = new VehicleImport().parse(List.of("AB-1", "AB-2"));
        assertEquals(2, result.size());
        assertTrue(result.getFirst() instanceof Vehicle);
    }

    @Test
    void invalidImportRowIsRejected() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> new VehicleImport().parse(List.of("AB-1", "")));
    }

    @Test
    void largeFileImportIsRejected() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> new VehicleImport().parse(java.util.Collections.nCopies(101, "AB-1")));
    }

    @Test
    void importReturnsTypedVehicles() throws Exception {
        assertTrue(VehicleImport.class.getDeclaredMethod("parse", List.class).getGenericReturnType().getTypeName().equals("java.util.List<fr.location.Vehicle>"));
    }

    @Test
    void foreignVehicleTypeIsRejected() throws Exception {
        assertFalse(new VehicleImport().accepts(new fr.location.external.Vehicle("AB-1")));
    }

    @Test
    void localVehicleTypeIsAccepted() throws Exception {
        assertTrue(new VehicleImport().accepts(vehicle()));
    }

}
