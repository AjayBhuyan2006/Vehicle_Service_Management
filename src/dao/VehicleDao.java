// File: dao/VehicleDao.java
package dao;

import model.Vehicle;
import java.util.List;

public interface VehicleDao {

    void           addVehicle(Vehicle vehicle);
    List<Vehicle>  findByCustomerId(int customerId);
    Vehicle        findById(int vehicleId);
    List<Vehicle>  findAll();
}