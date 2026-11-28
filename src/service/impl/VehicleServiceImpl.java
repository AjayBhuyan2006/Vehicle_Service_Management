// File: service/impl/VehicleServiceImpl.java
package service.impl;

import dao.VehicleDao;
import model.Vehicle;
import service.VehicleService;

import java.util.List;

public class VehicleServiceImpl implements VehicleService {

    private final VehicleDao vehicleDao;

    public VehicleServiceImpl(VehicleDao vehicleDao) {
        this.vehicleDao = vehicleDao;
    }

    @Override
    public void addVehicle(int customerId, String vehicleNumber, String type, String brand, String model) {
        if (vehicleNumber == null || vehicleNumber.isBlank())
            throw new IllegalArgumentException("Vehicle number cannot be empty.");
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Vehicle type cannot be empty.");
        if (brand == null || brand.isBlank())
            throw new IllegalArgumentException("Vehicle brand cannot be empty.");
        if (model == null || model.isBlank())
            throw new IllegalArgumentException("Vehicle model cannot be empty.");

        Vehicle vehicle = new Vehicle(customerId, vehicleNumber.toUpperCase(), type, brand, model);
        vehicleDao.addVehicle(vehicle);
    }

    @Override
    public List<Vehicle> getMyVehicles(int customerId) {
        return vehicleDao.findByCustomerId(customerId);
    }

    @Override
    public List<Vehicle> getAllVehicles() {
        return vehicleDao.findAll();
    }

    @Override
    public Vehicle getVehicleById(int vehicleId) {
        return vehicleDao.findById(vehicleId);
    }
}