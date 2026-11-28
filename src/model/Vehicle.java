// File: model/Vehicle.java
package model;

import java.sql.Timestamp;

public class Vehicle {

    private int       vehicleId;
    private int       customerId;
    private String    vehicleNumber;
    private String    vehicleType;
    private String    vehicleBrand;
    private String    vehicleModel;
    private Timestamp createdAt;

    public Vehicle() {}

    public Vehicle(int customerId, String vehicleNumber, String vehicleType,
                   String vehicleBrand, String vehicleModel) {
        this.customerId    = customerId;
        this.vehicleNumber = vehicleNumber;
        this.vehicleType   = vehicleType;
        this.vehicleBrand  = vehicleBrand;
        this.vehicleModel  = vehicleModel;
    }

    // Getters & Setters
    public int       getVehicleId()                    { return vehicleId; }
    public void      setVehicleId(int id)              { this.vehicleId = id; }

    public int       getCustomerId()                   { return customerId; }
    public void      setCustomerId(int id)             { this.customerId = id; }

    public String    getVehicleNumber()                { return vehicleNumber; }
    public void      setVehicleNumber(String num)      { this.vehicleNumber = num; }

    public String    getVehicleType()                  { return vehicleType; }
    public void      setVehicleType(String type)       { this.vehicleType = type; }

    public String    getVehicleBrand()                 { return vehicleBrand; }
    public void      setVehicleBrand(String brand)     { this.vehicleBrand = brand; }

    public String    getVehicleModel()                 { return vehicleModel; }
    public void      setVehicleModel(String model)     { this.vehicleModel = model; }

    public Timestamp getCreatedAt()                    { return createdAt; }
    public void      setCreatedAt(Timestamp t)         { this.createdAt = t; }

    @Override
    public String toString() {
        return String.format("[%d] %s | Type: %s | Brand: %s | Model: %s",
                vehicleId, vehicleNumber, vehicleType, vehicleBrand, vehicleModel);
    }
}