// File: ui/AdminDashboard.java
package ui;

import model.*;
import service.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class AdminDashboard {

    private final CustomerService       customerService;
    private final VehicleService        vehicleService;
    private final MechanicService       mechanicService;
    private final ServiceRequestService serviceRequestService;
    private final Scanner               scanner;

    public AdminDashboard(CustomerService customerService,
                          VehicleService vehicleService,
                          MechanicService mechanicService,
                          ServiceRequestService serviceRequestService,
                          Scanner scanner) {
        this.customerService       = customerService;
        this.vehicleService        = vehicleService;
        this.mechanicService       = mechanicService;
        this.serviceRequestService = serviceRequestService;
        this.scanner               = scanner;
    }

    public void show(Admin admin) {
        boolean running = true;
        while (running) {
            System.out.println("\n  Admin Dashboard   ");
            System.out.println("Welcome, " + admin.getName());
            System.out.println("1. Add Mechanic");
            System.out.println("2. View Customers");
            System.out.println("3. View Vehicles");
            System.out.println("4. View Service Requests");
            System.out.println("5. Assign Mechanic");
            System.out.println("6. Update Estimated Cost");
            System.out.println("7. Logout");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> addMechanic();
                    case "2" -> viewCustomers();
                    case "3" -> viewVehicles();
                    case "4" -> viewServiceRequests();
                    case "5" -> assignMechanic();
                    case "6" -> updateEstimatedCost();
                    case "7" -> {
                        System.out.println("Logged out successfully.");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addMechanic() {
        System.out.println("\n  Add Mechanic  ");
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Mobile: ");
        String mobile = scanner.nextLine().trim();
        System.out.print("Specialization (e.g. Engine, Tyres, Electricals): ");
        String spec = scanner.nextLine().trim();

        mechanicService.addMechanic(name, mobile, spec);
        System.out.println("Mechanic added successfully!");
    }

    private void viewCustomers() {
        System.out.println("\n  All Customers  ");
        List<Customer> customers = customerService.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
        } else {
            customers.forEach(System.out::println);
        }
    }

    private void viewVehicles() {
        System.out.println("\n  All Vehicles ");
        List<Vehicle> vehicles = vehicleService.getAllVehicles();
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles found.");
        } else {
            vehicles.forEach(System.out::println);
        }
    }

    private void viewServiceRequests() {
        System.out.println("\n  All Service Requests  ");
        List<ServiceRequest> requests = serviceRequestService.getAllRequests();
        if (requests.isEmpty()) {
            System.out.println("No service requests found.");
        } else {
            requests.forEach(System.out::println);
        }
    }

    private void assignMechanic() {
        System.out.println("\n  Assign Mechanic  ");
        viewServiceRequests();

        System.out.print("Enter Service ID: ");
        int serviceId = Integer.parseInt(scanner.nextLine().trim());

        System.out.println("\nAvailable Mechanics:");
        mechanicService.getAllMechanics().forEach(System.out::println);

        System.out.print("Enter Mechanic ID: ");
        int mechanicId = Integer.parseInt(scanner.nextLine().trim());

        serviceRequestService.assignMechanic(serviceId, mechanicId);
        System.out.println("Mechanic assigned successfully!");
    }

    private void updateEstimatedCost() {
        System.out.println("\n  Update Estimated Cost ");
        viewServiceRequests();

        System.out.print("Enter Service ID: ");
        int serviceId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Enter Estimated Cost: ");
        BigDecimal cost = new BigDecimal(scanner.nextLine().trim());

        serviceRequestService.setEstimatedCost(serviceId, cost);
        System.out.println("Estimated cost updated successfully!");
    }
}