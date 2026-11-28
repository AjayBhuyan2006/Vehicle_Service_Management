// File: service/impl/ServiceRequestServiceImpl.java
package service.impl;

import dao.ServiceRequestDao;
import dao.VehicleDao;
import model.ServiceRequest;
import model.Vehicle;
import service.ServiceRequestService;
import util.ServiceStatus;

import java.math.BigDecimal;
import java.util.List;

public class ServiceRequestServiceImpl implements ServiceRequestService {

    private final ServiceRequestDao serviceRequestDao;
    private final VehicleDao vehicleDao;

    public ServiceRequestServiceImpl(ServiceRequestDao serviceRequestDao, VehicleDao vehicleDao) {
        this.serviceRequestDao = serviceRequestDao;
        this.vehicleDao = vehicleDao;
    }

    @Override
    public void createRequest(int customerId, int vehicleId, String serviceType, String problemDesc) {

        Vehicle vehicle = vehicleDao.findById(vehicleId);
        if (vehicle == null)
            throw new IllegalArgumentException("Vehicle not found.");
        if (vehicle.getCustomerId() != customerId)
            throw new IllegalArgumentException("This vehicle does not belong to you.");
        if (serviceType == null || serviceType.isBlank())
            throw new IllegalArgumentException("Service type cannot be empty.");

        ServiceRequest request = new ServiceRequest(customerId, vehicleId, serviceType, problemDesc);
        serviceRequestDao.createRequest(request);
    }

    @Override
    public List<ServiceRequest> getMyRequests(int customerId) {
        return serviceRequestDao.findByCustomerId(customerId);
    }

    @Override
    public List<ServiceRequest> getMechanicJobs(int mechanicId) {
        return serviceRequestDao.findByMechanicId(mechanicId);
    }

    @Override
    public List<ServiceRequest> getAllRequests() {
        return serviceRequestDao.findAll();
    }

    @Override
    public ServiceRequest getRequestById(int serviceId) {
        return serviceRequestDao.findById(serviceId);
    }

    @Override
    public void assignMechanic(int serviceId, int mechanicId) {
        ServiceRequest sr = getAndValidate(serviceId);

        if (!sr.getStatus().equals(ServiceStatus.REQUESTED))
            throw new IllegalStateException("Can only assign mechanic to a REQUESTED service.");

        serviceRequestDao.assignMechanic(serviceId, mechanicId);
    }

    @Override
    public void setEstimatedCost(int serviceId, BigDecimal cost) {
        if (cost == null || cost.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Estimated cost must be a non-negative value.");

        getAndValidate(serviceId);
        serviceRequestDao.setEstimatedCost(serviceId, cost);
    }

    @Override
    public void startService(int serviceId, int mechanicId) {
        ServiceRequest sr = getAndValidate(serviceId);

        if (!sr.getStatus().equals(ServiceStatus.ASSIGNED))
            throw new IllegalStateException("Service must be in ASSIGNED status to start.");
        if (sr.getMechanicId() != mechanicId)
            throw new IllegalStateException("You are not assigned to this service.");

        serviceRequestDao.updateStatus(serviceId, ServiceStatus.IN_PROGRESS);
    }

    @Override
    public void completeService(int serviceId, int mechanicId) {
        ServiceRequest sr = getAndValidate(serviceId);

        if (!sr.getStatus().equals(ServiceStatus.IN_PROGRESS))
            throw new IllegalStateException("Service must be IN_PROGRESS to complete.");
        if (sr.getMechanicId() != mechanicId)
            throw new IllegalStateException("You are not assigned to this service.");

        serviceRequestDao.updateStatus(serviceId, ServiceStatus.COMPLETED);
    }

    @Override
    public void addFinalCost(int serviceId, int mechanicId, BigDecimal cost) {
        ServiceRequest sr = getAndValidate(serviceId);

        if (sr.getMechanicId() != mechanicId)
            throw new IllegalStateException("You are not assigned to this service.");
        if (cost == null || cost.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Final cost must be a non-negative value.");
        if (!sr.getStatus().equals(ServiceStatus.COMPLETED) &&
                !sr.getStatus().equals(ServiceStatus.IN_PROGRESS))
            throw new IllegalStateException("Can only add final cost for IN_PROGRESS or COMPLETED services.");

        serviceRequestDao.setFinalCost(serviceId, cost);
    }


    private ServiceRequest getAndValidate(int serviceId) {
        ServiceRequest sr = serviceRequestDao.findById(serviceId);
        if (sr == null)
            throw new IllegalArgumentException("Service request not found with ID: " + serviceId);
        return sr;
    }
}