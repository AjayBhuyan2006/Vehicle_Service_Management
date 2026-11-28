// File: ui/CustomerDashboard.java
package ui;

import com.mysql.cj.callback.MysqlCallbackHandler;
import model.Customer;
import model.ServiceRequest;
import model.Vehicle;
import service.CustomerService;
import service.PaymentService;
import service.ServiceRequestService;
import service.VehicleService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class CustomerDashboard {

    private final CustomerService       customerService;
    private final VehicleService        vehicleService;
    private final ServiceRequestService serviceRequestService;
    private final PaymentService        paymentService;
    private final Scanner               scanner;

    public CustomerDashboard(CustomerService customerService,
                             VehicleService vehicleService,
                             ServiceRequestService serviceRequestService,
                             PaymentService paymentService,
                             Scanner scanner) {
        this.customerService       = customerService;
        this.vehicleService        = vehicleService;
        this.serviceRequestService = serviceRequestService;
        this.paymentService        = paymentService;
        this.scanner               = scanner;
    }

    public void show(Customer customer) {
        boolean running = true;
        while (running) {
            System.out.println("\n  Customer Dashboard  ");
            System.out.println("Welcome, " + customer.getName());
            System.out.println("1. Add Vehicle");
            System.out.println("2. View My Vehicles");
            System.out.println("3. Create Service Request");
            System.out.println("4. Track My Requests");
            System.out.println("5. Pay for Service");
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> addVehicle(customer.getCustomerId());
                    case "2" -> viewMyVehicles(customer.getCustomerId());
                    case "3" -> createServiceRequest(customer.getCustomerId());
                    case "4" -> trackRequests(customer.getCustomerId());
                    case "5" -> payForService(customer.getCustomerId());
                    case "6" -> {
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

    private void addVehicle(int customerId) {
        System.out.println("\n  Add Vehicle  ");
        System.out.print("Vehicle Number (e.g. MH12AB1234): ");
        String number = scanner.nextLine().trim();
        System.out.print("Vehicle Type (Car/Bike/Truck): ");
        String type = scanner.nextLine().trim();
        System.out.print("Brand: ");
        String brand = scanner.nextLine().trim();
        System.out.print("Model: ");
        String model = scanner.nextLine().trim();

        vehicleService.addVehicle(customerId, number, type, brand, model);
        System.out.println("Vehicle added successfully!");
    }

    private void viewMyVehicles(int customerId) {
        System.out.println("\n My Vehicles ");
        List<Vehicle> vehicles = vehicleService.getMyVehicles(customerId);
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles registered yet.");
        } else {
            vehicles.forEach(System.out::println);
        }
    }

    private void createServiceRequest(int customerId) {
        System.out.println("\n  Create Service Request  ");

        List<Vehicle> vehicles = vehicleService.getMyVehicles(customerId);
        if (vehicles.isEmpty()) {
            System.out.println("Please add a vehicle first.");
            return;
        }

        System.out.println("Your Vehicles:");
        vehicles.forEach(System.out::println);

        System.out.print("Enter Vehicle ID: ");
        int vehicleId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Service Type (e.g. Oil Change, Tyre Repair): ");
        String serviceType = scanner.nextLine().trim();

        System.out.print("Problem Description: ");
        String problemDesc = scanner.nextLine().trim();

        serviceRequestService.createRequest(customerId, vehicleId, serviceType, problemDesc);
        System.out.println("Service request created successfully!");
    }

    private void trackRequests(int customerId) {
        System.out.println("\n  My Service Requests  ");
        List<ServiceRequest> requests = serviceRequestService.getMyRequests(customerId);
        if (requests.isEmpty()) {
            System.out.println("No service requests found.");
        } else {
            requests.forEach(System.out::println);

        }
    }

    private void payForService(int customerId) {
        System.out.println("\n  Pay for Service  ");
        trackRequests(customerId);

        System.out.print("Enter Service ID to pay: ");
        int serviceId = Integer.parseInt(scanner.nextLine().trim());

        System.out.println("Payment Methods: 1. Cash  2. Card  3. UPI");
        System.out.print("Choose payment method: ");
        String methodChoice = scanner.nextLine().trim();

        String method = switch (methodChoice) {
            case "1" -> "Cash";
            case "2" -> "Card";
            case "3" -> "UPI";
            default  -> "Cash";
        };

        paymentService.makePayment(serviceId, customerId, method);
        System.out.println("Payment successful! Thank you.");
    }
}