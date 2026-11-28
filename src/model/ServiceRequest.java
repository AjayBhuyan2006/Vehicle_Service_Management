// File: model/ServiceRequest.java
package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class ServiceRequest {

    private int        serviceId;
    private int        customerId;
    private int        vehicleId;
    private int        mechanicId;
    private String     serviceType;
    private String     problemDesc;
    private String     status;
    private BigDecimal estimatedCost;
    private BigDecimal finalCost;
    private Timestamp  requestedAt;
    private Timestamp  completedAt;

    public ServiceRequest() {}

    public ServiceRequest(int customerId, int vehicleId, String serviceType, String problemDesc) {
        this.customerId  = customerId;
        this.vehicleId   = vehicleId;
        this.serviceType = serviceType;
        this.problemDesc = problemDesc;
    }

    // Getters & Setters
    public int        getServiceId()                        { return serviceId; }
    public void       setServiceId(int id)                  { this.serviceId = id; }

    public int        getCustomerId()                       { return customerId; }
    public void       setCustomerId(int id)                 { this.customerId = id; }

    public int        getVehicleId()                        { return vehicleId; }
    public void       setVehicleId(int id)                  { this.vehicleId = id; }

    public int        getMechanicId()                       { return mechanicId; }
    public void       setMechanicId(int id)                 { this.mechanicId = id; }

    public String     getServiceType()                      { return serviceType; }
    public void       setServiceType(String type)           { this.serviceType = type; }

    public String     getProblemDesc()                      { return problemDesc; }
    public void       setProblemDesc(String desc)           { this.problemDesc = desc; }

    public String     getStatus()                           { return status; }
    public void       setStatus(String status)              { this.status = status; }

    public BigDecimal getEstimatedCost()                    { return estimatedCost; }
    public void       setEstimatedCost(BigDecimal cost)     { this.estimatedCost = cost; }

    public BigDecimal getFinalCost()                        { return finalCost; }
    public void       setFinalCost(BigDecimal cost)         { this.finalCost = cost; }

    public Timestamp  getRequestedAt()                      { return requestedAt; }
    public void       setRequestedAt(Timestamp t)           { this.requestedAt = t; }

    public Timestamp  getCompletedAt()                      { return completedAt; }
    public void       setCompletedAt(Timestamp t)           { this.completedAt = t; }

    @Override
    public String toString() {
        return String.format(
                "[ID:%d] VehicleID:%d | Type: %s | Status: %s | Est: %s | Final: %s | Requested: %s",
                serviceId, vehicleId, serviceType, status,
                estimatedCost != null ? estimatedCost : "N/A",
                finalCost     != null ? finalCost     : "N/A",
                requestedAt);
    }
}