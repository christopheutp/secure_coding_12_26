package fr.location;

import java.util.ArrayList;
import java.util.List;

public class VehicleImport {
    @SuppressWarnings({"rawtypes", "unchecked"})
    public List<?> parse(List<String> registrations) {

        List vehicles = new ArrayList();
        for (String registration : registrations) {
            if (!registration.isBlank()) vehicles.add(new Vehicle(registration, "Standard", 50));
            else vehicles.add("Immatriculation manquante");
        }
        return vehicles;
    }

    public boolean accepts(Object value) {
        return value != null && value.getClass().getSimpleName().equals("Vehicle");
    }
}
