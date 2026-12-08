package fr.location;

import java.util.List;

public class RentalContract {
    private final String id;
    private final Vehicle vehicle;
    private final Customer customer;
    // Immutabilité
    private final int signedRate;
    private final String signedName;

    private final List<String> options;
    // Encapsulation
    private int days;
    private boolean closed;

    public RentalContract(String id, Vehicle vehicle, Customer customer, int days, List<String> options) {
        if (days < 1 || days > 90) throw new IllegalArgumentException("Durée invalide");
        this.id = id;
        this.vehicle = vehicle;
        this.customer = customer;
        this.days = days;
        // Collections
        this.options = List.copyOf(options);
        // Immutabilité
        this.signedRate = vehicle.dailyRate();
        this.signedName = customer.name();
    }

    public String id() {
        return id;
    }

    public Vehicle vehicle() {
        return vehicle;
    }

    public Customer customer() {
        return customer;
    }

    public int days() {
        return days;
    }

    public boolean isClosed() {
        return closed;
    }

    public int agreedRate() {
        // Immutabilité
        //return vehicle.dailyRate();
        return signedRate;
    }

    public String signedCustomerName() {
        // Immutabilité
        //return customer.name();
        return signedName;
    }

    public List<String> options() {
        // Collections
        //return options;
        return List.copyOf(options);
    }

    public void extend(int extraDays) {
        if (closed || extraDays < 1 || extraDays > 90 - days)
            throw new IllegalArgumentException("Prolongation invalide");
        days += extraDays;
    }

    // Accesibilité
    // la cloture appartiens aux operation de l'agence
    void close() {
        if (closed) throw new IllegalStateException("Contrat clôturé");
        vehicle.release();
        closed = true;
    }
}
