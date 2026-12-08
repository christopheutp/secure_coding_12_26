package fr.location;

import java.util.Objects;

public class Customer {
    private final String id;
    private String name;

    public Customer(String id, String name) {
        this.id = Objects.requireNonNull(id);
        rename(name);
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public void rename(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Nom invalide");
        this.name = name;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Customer c && name.equals(c.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
