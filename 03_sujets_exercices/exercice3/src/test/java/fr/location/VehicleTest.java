package fr.location;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.lang.reflect.Modifier;

class VehicleTest extends RentalFixture {
    @Test
    void newVehicleIsAvailable() throws Exception {
        assertTrue(vehicle().isAvailable());
    }

    @Test
    void normalRentalMakesVehicleUnavailable() throws Exception {
        Vehicle v = vehicle();
        v.rent();
        assertFalse(v.isAvailable());
    }

    @Test
    void secondRentalIsRejected() throws Exception {
        Vehicle v = vehicle();
        v.rent();
        assertThrows(IllegalStateException.class, v::rent);
    }

    @Test
    void returnedVehicleIsAvailable() throws Exception {
        Vehicle v = vehicle();
        v.rent();
        v.release();
        assertTrue(v.isAvailable());
    }

    @Test
    void maintenanceStarts() throws Exception {
        Vehicle v = vehicle();
        v.startMaintenance();
        assertFalse(v.isAvailable());
    }

    @Test
    void maintenanceEnds() throws Exception {
        Vehicle v = vehicle();
        v.startMaintenance();
        v.finishMaintenance();
        assertTrue(v.isAvailable());
    }

    @Test
    void rentedVehicleCannotEnterMaintenance() throws Exception {
        Vehicle v = vehicle();
        v.rent();
        assertThrows(IllegalStateException.class, v::startMaintenance);
    }

    @Test
    void maintenanceVehicleCannotBeRented() throws Exception {
        Vehicle v = vehicle();
        v.startMaintenance();
        assertThrows(IllegalStateException.class, v::rent);
    }

    @Test
    void rateChanges() throws Exception {
        Vehicle v = vehicle();
        v.updateRate(80);
        assertEquals(80, v.dailyRate());
    }

    @Test
    void invalidRateIsRejected() throws Exception {
        Vehicle v = vehicle();
        assertThrows(IllegalArgumentException.class, () -> v.updateRate(0));
        assertEquals(50, v.dailyRate());
    }

    @Test
    void rentalStateIsPrivate() throws Exception {
        assertTrue(Modifier.isPrivate(Vehicle.class.getDeclaredField("rented").getModifiers()));
    }

    @Test
    void maintenanceStateIsPrivate() throws Exception {
        assertTrue(Modifier.isPrivate(Vehicle.class.getDeclaredField("maintenance").getModifiers()));
    }

    @Test
    void rentCannotBeOverridden() throws Exception {
        assertTrue(Modifier.isFinal(Vehicle.class.getDeclaredMethod("rent").getModifiers()));
    }

    @Test
    void vehiclesWithSameRegistrationAreEqual() throws Exception {
        assertEquals(vehicle(), new Vehicle("AB-123-CD", "Autre", 80));
    }

    @Test
    void equalVehiclesHaveSameHash() throws Exception {
        assertEquals(vehicle().hashCode(), new Vehicle("AB-123-CD", "Autre", 80).hashCode());
    }

    @Test
    void differentRegistrationsAreDistinct() throws Exception {
        assertNotEquals(vehicle(), new Vehicle("ZZ-999-ZZ", "Clio", 50));
    }

}
