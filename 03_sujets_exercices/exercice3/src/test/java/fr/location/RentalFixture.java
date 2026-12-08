package fr.location;

import org.junit.jupiter.api.BeforeEach;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

abstract class RentalFixture {
    @BeforeEach
    void resetAgencyState() throws IllegalAccessException {
        // Chaque cas démarre sans les données des exécutions précédentes.
        for (Field field : Agency.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && Collection.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                ((Collection<?>) field.get(null)).clear();
            }
        }
    }

    Vehicle vehicle() {
        return new Vehicle("AB-123-CD", "Clio", 50);
    }

    Customer customer() {
        return new Customer("C01", "Camille");
    }

    Agency agency() {
        return new Agency("Agence", new ArrayList<>());
    }

    Agency stocked() {
        Agency a = agency();
        a.registerVehicle(vehicle());
        a.registerCustomer(customer());
        return a;
    }

    RentalContract rent(Agency a) {
        return a.rent("L01", "AB-123-CD", "C01", 3, List.of("GPS"));
    }
}
