// File: service/VehicleService.java
package service;

import model.Vehicle;
import java.util.List;

public interface VehicleService {

    void          addVehicle(int customerId, String vehicleNumber, String type, String brand, String model);
    List<Vehicle> getMyVehicles(int customerId);
    List<Vehicle> getAllVehicles();
    Vehicle       getVehicleById(int vehicleId);
}