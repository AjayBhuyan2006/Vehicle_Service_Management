// File: ui/MenuPage.java
package ui;

import dao.AdminDao;
import model.Admin;
import model.Customer;
import model.Mechanic;
import service.*;

import java.util.Scanner;

public class MenuPage {

    private final CustomerService       customerService;
    private final VehicleService        vehicleService;
    private final MechanicService       mechanicService;
    private final ServiceRequestService serviceRequestService;
    private final PaymentService        paymentService;
    private final AdminDao              adminDao;
    private final Scanner               scanner;

    // Dashboard instances
    private final CustomerDashboard customerDashboard;
    private final AdminDashboard    adminDashboard;
    private final MechanicDashboard mechanicDashboard;

    public MenuPage(CustomerService customerService,
                    VehicleService vehicleService,
                    MechanicService mechanicService,
                    ServiceRequestService serviceRequestService,
                    PaymentService paymentService,
                    AdminDao adminDao,
                    Scanner scanner) {

        this.customerService       = customerService;
        this.vehicleService        = vehicleService;
        this.mechanicService       = mechanicService;
        this.serviceRequestService = serviceRequestService;
        this.paymentService        = paymentService;
        this.adminDao              = adminDao;
        this.scanner               = scanner;

        this.customerDashboard = new CustomerDashboard(
                customerService, vehicleService, serviceRequestService, paymentService, scanner);

        this.adminDashboard = new AdminDashboard(
                customerService, vehicleService, mechanicService, serviceRequestService, scanner);

        this.mechanicDashboard = new MechanicDashboard(serviceRequestService, scanner);
    }

    public void start() {
        System.out.println(" ");
        System.out.println("  Vehicle Service Management System (VSMS)  ");
        System.out.println(" ");

        boolean running = true;
        while (running) {
            System.out.println("\n  Main Menu ");
            System.out.println("1. Register");
            System.out.println("2. Login as Customer");
            System.out.println("3. Login as Admin");
            System.out.println("4. Login as Mechanic");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> registerCustomer();
                    case "2" -> loginCustomer();
                    case "3" -> loginAdmin();
                    case "4" -> loginMechanic();
                    case "5" -> {
                        System.out.println("Thank you for using VSMS. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void registerCustomer() {
        System.out.println("\n  Customer Registration  ");
        System.out.print("Full Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Mobile: ");
        String mobile = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        System.out.print("Address: ");
        String address = scanner.nextLine().trim();

        customerService.register(name, mobile, email, password, address);
        System.out.println("Registration successful! You can now login.");
    }

    private void loginCustomer() {
        System.out.println("\n--- Customer Login ---");
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        Customer customer = customerService.login(email, password);
        System.out.println("Login successful! Welcome, " + customer.getName());
        customerDashboard.show(customer);
    }

    private void loginAdmin() {
        System.out.println("\n  Admin Login ");
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        Admin admin = adminDao.findByEmail(email);
        if (admin == null || !admin.getPassword().equals(password)) {
            System.out.println("Invalid admin credentials.");
            return;
        }
        System.out.println("Admin login successful! Welcome, " + admin.getName());
        adminDashboard.show(admin);
    }

    private void loginMechanic() {
        System.out.println("\n Mechanic Login  ");
        System.out.print("Mobile Number: ");
        String mobile = scanner.nextLine().trim();

        Mechanic mechanic = mechanicService.loginByMobile(mobile);
        System.out.println("Login successful! Welcome, " + mechanic.getName());
        mechanicDashboard.show(mechanic);
    }
}