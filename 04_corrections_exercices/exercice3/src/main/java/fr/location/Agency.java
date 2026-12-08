package fr.location;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Agency {
    private final String name;
    // Etat static
    private final List<Customer> customers = new ArrayList<>();
    private final List<RentalContract> contracts = new ArrayList<>();
    private final List<Vehicle> vehicles;
    private final List<String> activity = new ArrayList<>();

    public Agency(String name, List<Vehicle> vehicles) {
        this.name = name;
        // Collections
        this.vehicles = new ArrayList<>(vehicles);
    }

    public String name() {
        return name;
    }

    public List<Vehicle> vehicles() {
        return List.copyOf(vehicles);
    }

    public List<Customer> customers() {
        return List.copyOf(customers);
    }

    public List<RentalContract> contracts() {
        return List.copyOf(contracts);
    }

    public List<String> activity() {
        return List.copyOf(activity);
    }

    public void registerVehicle(Vehicle vehicle) {
        if (vehicles.contains(vehicle)) throw new IllegalArgumentException("Immatriculation existante");
        vehicles.add(vehicle);
    }

    public void registerCustomer(Customer customer) {
        if (customers.contains(customer)) throw new IllegalArgumentException("Client existant");
        customers.add(customer);
    }

    public Vehicle findVehicle(String registration) {
        return vehicles.stream().filter(v -> v.registration().equals(registration)).findFirst().orElseThrow();
    }

    public Customer findCustomer(String id) {
        return customers.stream().filter(c -> c.id().equals(id)).findFirst().orElseThrow();
    }

    public RentalContract findContract(String id) {
        return contracts.stream().filter(c -> c.id().equals(id)).findFirst().orElseThrow();
    }

    public RentalContract rent(String id, String registration, String customerId, int days, List<String> options) {
        if (contracts.stream().anyMatch(c -> c.id().equals(id))) throw new IllegalArgumentException("Contrat existant");
        Vehicle vehicle = findVehicle(registration);
        Customer customer = findCustomer(customerId);
        RentalContract contract = new RentalContract(id, vehicle, customer, days, options);
        reserve(vehicle);
        contracts.add(contract);
        recordActivity("Location " + id);
        return contract;
    }

    // Accesibilite / Heritage
    private void reserve(Vehicle vehicle) {
        if (!vehicle.isAvailable()) throw new IllegalStateException("Véhicule indisponible");
        vehicle.rent();
    }

    public void extend(String id, int days) {
        findContract(id).extend(days);
    }

    public void close(String id) {
        findContract(id).close();
        recordActivity("Restitution " + id);
    }

    public void transfer(String registration, Agency target) {
        if (target == this) throw new IllegalArgumentException("Agence identique");
        Vehicle vehicle = findVehicle(registration);
        if (!vehicle.isAvailable()) throw new IllegalStateException("Véhicule indisponible");
        target.registerVehicle(vehicle);
        vehicles.remove(vehicle);
    }

    public void importVehicles(String prefix, int count) {
        //if (count < 0) throw new IllegalArgumentException("Quantité invalide");
        // Quantite verifie avant de creer les vehicules
        if (count < 0 || count > 100) throw new IllegalArgumentException("Quantité invalide");
        List<Vehicle> batch = new ArrayList<>();
        for (int i = 0; i < count; i++) batch.add(new Vehicle(prefix + i, "Standard", 50));
        Set<Vehicle> unique = new HashSet<>(vehicles);
        for (Vehicle vehicle : batch) {
            if (!unique.add(vehicle)) throw new IllegalArgumentException("Immatriculation existante");
        }
        vehicles.addAll(batch);
    }

    public void recordActivity(String event) {
        // Memoire
        // l'historique conserve 200 elements les plus recents
        if(activity.size() >= 200) activity.removeFirst();
        activity.add(event);
    }

    public void clearActivity() {
        activity.clear();
    }
}
