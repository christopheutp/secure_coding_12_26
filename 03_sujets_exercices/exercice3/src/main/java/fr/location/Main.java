package fr.location;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Agency agency = new Agency("Lille", new ArrayList<>());
        agency.registerVehicle(new Vehicle("AB-123-CD", "Clio", 50));
        agency.registerCustomer(new Customer("C01", "Camille Martin"));
        RentalContract contract = agency.rent("L01", "AB-123-CD", "C01", 3, List.of("GPS"));
        System.out.println("Agence : " + agency.name());
        System.out.println("Contrat : " + contract.id());
        System.out.println("Client : " + contract.signedCustomerName());
        System.out.println("Tarif journalier : " + contract.agreedRate() + " EUR");
        System.out.println("Durée : " + contract.days() + " jours");
    }
}
