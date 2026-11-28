// File: service/ServiceRequestService.java
package service;

import model.ServiceRequest;
import java.math.BigDecimal;
import java.util.List;

public interface ServiceRequestService {

    void                 createRequest(int customerId, int vehicleId, String serviceType, String problemDesc);
    List<ServiceRequest> getMyRequests(int customerId);
    List<ServiceRequest> getMechanicJobs(int mechanicId);
    List<ServiceRequest> getAllRequests();
    ServiceRequest       getRequestById(int serviceId);

    void assignMechanic(int serviceId, int mechanicId);
    void setEstimatedCost(int serviceId, BigDecimal cost);
    void startService(int serviceId, int mechanicId);
    void completeService(int serviceId, int mechanicId);
    void addFinalCost(int serviceId, int mechanicId, BigDecimal cost);
}