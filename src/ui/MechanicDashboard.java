// File: ui/MechanicDashboard.java
package ui;

import model.Mechanic;
import model.ServiceRequest;
import service.ServiceRequestService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class MechanicDashboard {

    private final ServiceRequestService serviceRequestService;
    private final Scanner               scanner;

    public MechanicDashboard(ServiceRequestService serviceRequestService, Scanner scanner) {
        this.serviceRequestService = serviceRequestService;
        this.scanner               = scanner;
    }

    public void show(Mechanic mechanic) {
        boolean running = true;
        while (running) {
            System.out.println("\n  Mechanic Dashboard  ");
            System.out.println("Welcome, " + mechanic.getName());
            System.out.println("1. View Assigned Jobs");
            System.out.println("2. Start Service (IN_PROGRESS)");
            System.out.println("3. Complete Service (COMPLETED)");
            System.out.println("4. Add Final Cost");
            System.out.println("5. Logout");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> viewAssignedJobs(mechanic.getMechanicId());
                    case "2" -> startService(mechanic.getMechanicId());
                    case "3" -> completeService(mechanic.getMechanicId());
                    case "4" -> addFinalCost(mechanic.getMechanicId());
                    case "5" -> {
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

    private void viewAssignedJobs(int mechanicId) {
        System.out.println("\n  Assigned Jobs  ");
        List<ServiceRequest> jobs = serviceRequestService.getMechanicJobs(mechanicId);
        if (jobs.isEmpty()) {
            System.out.println("No jobs assigned.");
        } else {
            jobs.forEach(System.out::println);
        }
    }

    private void startService(int mechanicId) {
        System.out.println("\n Start Service  ");
        viewAssignedJobs(mechanicId);

        System.out.print("Enter Service ID to start: ");
        int serviceId = Integer.parseInt(scanner.nextLine().trim());

        serviceRequestService.startService(serviceId, mechanicId);
        System.out.println("Service started! Status updated to IN_PROGRESS.");
    }

    private void completeService(int mechanicId) {
        System.out.println("\n Complete Service  ");
        viewAssignedJobs(mechanicId);

        System.out.print("Enter Service ID to complete: ");
        int serviceId = Integer.parseInt(scanner.nextLine().trim());

        serviceRequestService.completeService(serviceId, mechanicId);
        System.out.println("Service completed! Status updated to COMPLETED.");
    }

    private void addFinalCost(int mechanicId) {
        System.out.println("\n Add Final Cost   ");
        viewAssignedJobs(mechanicId);

        System.out.print("Enter Service ID: ");
        int serviceId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Enter Final Cost: ");
        BigDecimal cost = new BigDecimal(scanner.nextLine().trim());

        serviceRequestService.addFinalCost(serviceId, mechanicId, cost);
        System.out.println("Final cost added successfully!");
    }
}