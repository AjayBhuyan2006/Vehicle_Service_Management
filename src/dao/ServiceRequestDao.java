// File: dao/ServiceRequestDao.java
package dao;

import model.ServiceRequest;
import java.math.BigDecimal;
import java.util.List;

public interface ServiceRequestDao {

    void                  createRequest(ServiceRequest request);
    ServiceRequest        findById(int serviceId);
    List<ServiceRequest>  findByCustomerId(int customerId);
    List<ServiceRequest>  findByMechanicId(int mechanicId);
    List<ServiceRequest>  findAll();

    void updateStatus(int serviceId, String newStatus);
    void assignMechanic(int serviceId, int mechanicId);
    void setEstimatedCost(int serviceId, BigDecimal cost);
    void setFinalCost(int serviceId, BigDecimal cost);
}