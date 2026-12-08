package fr.location;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.lang.reflect.Modifier;

class ContractTest extends RentalFixture {
    @Test
    void normalContractKeepsAgreedRate() throws Exception {
        assertEquals(50, rent(stocked()).agreedRate());
    }

    @Test
    void signedRateSurvivesCatalogChange() throws Exception {
        Agency a = stocked();
        RentalContract c = rent(a);
        a.findVehicle("AB-123-CD").updateRate(80);
        assertEquals(80, a.findVehicle("AB-123-CD").dailyRate());
        assertEquals(50, c.agreedRate());
    }

    @Test
    void signedNameSurvivesRename() throws Exception {
        Agency a = stocked();
        RentalContract c = rent(a);
        a.findCustomer("C01").rename("Dominique");
        assertEquals("Camille", c.signedCustomerName());
    }

    @Test
    void contractDoesNotShareInputOptions() throws Exception {
        Agency a = stocked();
        List<String> opts = new ArrayList<>(List.of("GPS"));
        RentalContract c = a.rent("L01", "AB-123-CD", "C01", 3, opts);
        opts.clear();
        assertEquals(List.of("GPS"), c.options());
    }

    @Test
    void contractOptionsCannotBeCleared() throws Exception {
        Agency a = stocked();
        RentalContract c = a.rent("L01", "AB-123-CD", "C01", 3, new ArrayList<>(List.of("GPS")));
        try { c.options().clear();
        } catch (UnsupportedOperationException ignored) { } assertEquals(List.of("GPS"), c.options());
    }

    @Test
    void contractDurationIsPrivate() throws Exception {
        assertTrue(Modifier.isPrivate(RentalContract.class.getDeclaredField("days").getModifiers()));
    }

    @Test
    void contractCloseIsInternal() throws Exception {
        assertFalse(Modifier.isPublic(RentalContract.class.getDeclaredMethod("close").getModifiers()));
    }

    @Test
    void contractCanBeExtended() throws Exception {
        Agency a = stocked();
        RentalContract c = rent(a);
        a.extend("L01", 2);
        assertEquals(5, c.days());
    }

    @Test
    void invalidExtensionIsRejected() throws Exception {
        Agency a = stocked();
        RentalContract c = rent(a);
        assertThrows(IllegalArgumentException.class, () -> a.extend("L01", 90));
        assertEquals(3, c.days());
    }

    @Test
    void contractCanBeClosed() throws Exception {
        Agency a = stocked();
        RentalContract c = rent(a);
        a.close("L01");
        assertTrue(c.isClosed());
        assertTrue(c.vehicle().isAvailable());
    }

    @Test
    void closedContractCannotBeExtended() throws Exception {
        Agency a = stocked();
        rent(a);
        a.close("L01");
        assertThrows(IllegalArgumentException.class, () -> a.extend("L01", 1));
    }

    @Test
    void customersWithSameIdAreEqual() throws Exception {
        assertEquals(customer(), new Customer("C01", "Autre"));
    }

    @Test
    void customerHashSurvivesRename() throws Exception {
        Customer c = customer();
        Set<Customer> set = new HashSet<>();
        set.add(c);
        c.rename("Dominique");
        assertTrue(set.contains(c));
    }

}
