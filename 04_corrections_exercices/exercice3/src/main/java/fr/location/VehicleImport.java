package fr.location;

import java.util.ArrayList;
import java.util.List;

public class VehicleImport {
    @SuppressWarnings({"rawtypes", "unchecked"})
    // Generiques
    //public List<?> parse(List<String> registrations) {
    public List<Vehicle> parse(List<String> registrations) {
        // Limiter les enregistrements
        if (registrations.size() > 100) throw new IllegalArgumentException("Too many registrations");

        List<Vehicle> vehicles = new ArrayList<>();
        for (String registration : registrations) {
            if (!registration.isBlank()) vehicles.add(new Vehicle(registration, "Standard", 50));
            //else vehicles.add("Immatriculation manquante");
            else throw new IllegalArgumentException("Invalid registration");
        }
        return vehicles;
    }

    public boolean accepts(Object value) {
        // Comparaison
        // deux classes de packages differents peuvent porter le meme nom
        return value != null && value.getClass() == Vehicle.class;
    }
}
