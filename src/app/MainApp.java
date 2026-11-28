
package app;

import dao.*;
import dao.impl.*;
import service.*;
import service.impl.*;
import ui.MenuPage;

import java.util.Scanner;

public class MainApp {

    public static void main(String[] args) {


        CustomerDao       customerDao       = new CustomerDaoImpl();
        VehicleDao        vehicleDao        = new VehicleDaoImpl();
        MechanicDao       mechanicDao       = new MechanicDaoImpl();
        ServiceRequestDao serviceRequestDao = new ServiceRequestDaoImpl();
        PaymentDao        paymentDao        = new PaymentDaoImpl();
        AdminDao          adminDao          = new AdminDaoImpl();


        CustomerService       customerService       = new CustomerServiceImpl(customerDao);
        VehicleService        vehicleService        = new VehicleServiceImpl(vehicleDao);
        MechanicService       mechanicService       = new MechanicServiceImpl(mechanicDao);
        ServiceRequestService serviceRequestService = new ServiceRequestServiceImpl(serviceRequestDao, vehicleDao);
        PaymentService        paymentService        = new PaymentServiceImpl(paymentDao, serviceRequestDao);

        Scanner scanner = new Scanner(System.in);


        MenuPage menuPage = new MenuPage(
                customerService,
                vehicleService,
                mechanicService,
                serviceRequestService,
                paymentService,
                adminDao,
                scanner
        );


        menuPage.start();

      

        scanner.close();
    }
}