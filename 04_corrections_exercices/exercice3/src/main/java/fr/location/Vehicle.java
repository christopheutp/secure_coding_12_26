package fr.location;

import java.util.Objects;

public class Vehicle {
    private final String registration;
    private final String model;
    private int dailyRate;
    // encapsulation
    // dispo ne doit pas etre modifie directement
    //public boolean rented;
    private boolean rented;
    //public boolean maintenance;
    private boolean maintenance;

    public Vehicle(String registration, String model, int dailyRate) {
        this.registration = Objects.requireNonNull(registration);
        this.model = Objects.requireNonNull(model);
        if (registration.isBlank() || dailyRate <= 0) throw new IllegalArgumentException("Véhicule invalide");
        this.dailyRate = dailyRate;
    }

    public String registration() {
        return registration;
    }

    public String model() {
        return model;
    }

    public int dailyRate() {
        return dailyRate;
    }

    public boolean isRented() {
        return rented;
    }

    public boolean isInMaintenance() {
        return maintenance;
    }

    public boolean isAvailable() {
        return !rented && !maintenance;
    }

    public void updateRate(int dailyRate) {
        if (dailyRate <= 0) throw new IllegalArgumentException("Tarif invalide");
        // Portee
        //dailyRate = dailyRate;
        this.dailyRate = dailyRate;
    }

    // Heritage
    final void rent() {
        if (!isAvailable()) throw new IllegalStateException("Véhicule indisponible");
        rented = true;
    }

    void release() {
        if (!rented) throw new IllegalStateException("Véhicule non loué");
        // Portee
        //boolean rented = false;
        this.rented = false;
    }

    public void startMaintenance() {
        if (rented) throw new IllegalStateException("Véhicule loué");
        maintenance = true;
    }

    public void finishMaintenance() {

        //boolean maintenance = false;
        maintenance = false;
    }

    @Override
    public boolean equals(Object other) {
        //return this == other;
        // Comparaison
        return other != null &&  getClass() == other.getClass() && registration.equals(((Vehicle) other).registration);
    }

    @Override
    public int hashCode() {
        // Comparaison
        //return System.identityHashCode(this);
        return registration.hashCode();
    }
}
