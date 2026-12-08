package fr.location;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.lang.reflect.Modifier;

class AgencyTest extends RentalFixture {
    @Test
    void vehicleCanBeRegistered() throws Exception {
        Agency a = agency();
        a.registerVehicle(vehicle());
        assertEquals(1, a.vehicles().size());
    }

    @Test
    void duplicateRegistrationIsRejected() throws Exception {
        Agency a = agency();
        a.registerVehicle(vehicle());
        assertThrows(IllegalArgumentException.class, () -> a.registerVehicle(vehicle()));
        assertEquals(1, a.vehicles().size());
    }

    @Test
    void agencyDoesNotShareInputFleet() throws Exception {
        List<Vehicle> input = new ArrayList<>();
        input.add(vehicle());
        Agency a = new Agency("Lille", input);
        input.clear();
        assertEquals(1, a.vehicles().size());
    }

    @Test
    void fleetCannotBeCleared() throws Exception {
        Agency a = stocked();
        List<Vehicle> result = a.vehicles();
        try { result.clear();
        } catch (UnsupportedOperationException ignored) { } assertEquals(1, a.vehicles().size());
    }

    @Test
    void agenciesHaveIndependentFleets() throws Exception {
        Agency a = stocked();
        Agency b = agency();
        assertTrue(b.vehicles().isEmpty());
        assertEquals(1, a.vehicles().size());
    }

    @Test
    void agenciesHaveIndependentCustomers() throws Exception {
        Agency a = agency();
        Agency b = agency();
        a.registerCustomer(customer());
        assertTrue(b.customers().isEmpty());
    }

    @Test
    void agenciesHaveIndependentContracts() throws Exception {
        Agency a = stocked();
        Agency b = agency();
        rent(a);
        assertTrue(b.contracts().isEmpty());
    }

    @Test
    void agenciesHaveIndependentActivity() throws Exception {
        Agency a = agency();
        Agency b = agency();
        a.recordActivity("Entrée");
        assertTrue(b.activity().isEmpty());
    }

    @Test
    void customersCannotBeCleared() throws Exception {
        Agency a = stocked();
        try { a.customers().clear();
        } catch (UnsupportedOperationException ignored) { } assertEquals(1, a.customers().size());
    }

    @Test
    void customerCanBeFound() throws Exception {
        Agency a = stocked();
        assertEquals("Camille", a.findCustomer("C01").name());
    }

    @Test
    void duplicateCustomerIdIsRejected() throws Exception {
        Agency a = stocked();
        assertThrows(IllegalArgumentException.class, () -> a.registerCustomer(new Customer("C01", "Autre")));
    }

    @Test
    void differentCustomersWithSameNameAreAccepted() throws Exception {
        Agency a = stocked();
        a.registerCustomer(new Customer("C02", "Camille"));
        assertEquals(2, a.customers().size());
    }

    @Test
    void normalRentalCreatesContract() throws Exception {
        Agency a = stocked();
        RentalContract c = rent(a);
        assertEquals("L01", c.id());
        assertEquals(1, a.contracts().size());
    }

    @Test
    void duplicateContractIdIsRejected() throws Exception {
        Agency a = stocked();
        rent(a);
        assertThrows(IllegalArgumentException.class, () -> rent(a));
    }

    @Test
    void unavailableVehicleCannotBeRentedAgain() throws Exception {
        Agency a = stocked();
        rent(a);
        assertThrows(IllegalStateException.class, () -> a.rent("L02", "AB-123-CD", "C01", 2, List.of()));
    }

    @Test
    void reservationIsInternal() throws Exception {
        assertTrue(Modifier.isPrivate(Agency.class.getDeclaredMethod("reserve", Vehicle.class).getModifiers()));
    }

    @Test
    void reservationCannotBeOverridden() throws Exception {
        int m = Agency.class.getDeclaredMethod("reserve", Vehicle.class).getModifiers();
        assertTrue(Modifier.isPrivate(m) || Modifier.isFinal(m) || Modifier.isFinal(Agency.class.getModifiers()));
    }

    @Test
    void availableVehicleCanBeTransferred() throws Exception {
        Agency a = stocked();
        Agency b = agency();
        a.transfer("AB-123-CD", b);
        assertTrue(a.vehicles().isEmpty());
        assertEquals(1, b.vehicles().size());
    }

    @Test
    void rentedVehicleCannotBeTransferred() throws Exception {
        Agency a = stocked();
        rent(a);
        Agency b = agency();
        assertThrows(IllegalStateException.class, () -> a.transfer("AB-123-CD", b));
        assertTrue(b.vehicles().isEmpty());
    }

    @Test
    void transferToSameAgencyIsRejected() throws Exception {
        Agency a = stocked();
        assertThrows(IllegalArgumentException.class, () -> a.transfer("AB-123-CD", a));
    }

    @Test
    void activityIsBounded() throws Exception {
        Agency a = agency();
        for (int i=0;
        i<250;
        i++) a.recordActivity("E"+i);
        assertEquals(200, a.activity().size());
        assertEquals("E50", a.activity().getFirst());
        assertEquals("E249", a.activity().getLast());
    }

}
