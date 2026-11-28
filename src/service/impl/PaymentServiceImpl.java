// File: service/impl/PaymentServiceImpl.java
package service.impl;

import dao.PaymentDao;
import dao.ServiceRequestDao;
import model.Payment;
import model.ServiceRequest;
import service.PaymentService;
import util.PaymentStatus;
import util.ServiceStatus;

import java.sql.Timestamp;
import java.time.Instant;

public class PaymentServiceImpl implements PaymentService {

    private final PaymentDao        paymentDao;
    private final ServiceRequestDao serviceRequestDao;

    public PaymentServiceImpl(PaymentDao paymentDao, ServiceRequestDao serviceRequestDao) {
        this.paymentDao        = paymentDao;
        this.serviceRequestDao = serviceRequestDao;
    }

    @Override
    public void makePayment(int serviceId, int customerId, String paymentMethod) {

        ServiceRequest sr = serviceRequestDao.findById(serviceId);

        if (sr == null)
            throw new IllegalArgumentException("Service request not found.");
        if (sr.getCustomerId() != customerId)
            throw new IllegalArgumentException("This service does not belong to you.");
        if (!sr.getStatus().equals(ServiceStatus.COMPLETED))
            throw new IllegalStateException("Payment can only be made after service is COMPLETED.");
        if (sr.getFinalCost() == null)
            throw new IllegalStateException("Final cost has not been set yet. Please wait for the mechanic.");


        Payment existing = paymentDao.findByServiceId(serviceId);
        if (existing != null && existing.getPaymentStatus().equals(PaymentStatus.SUCCESS))
            throw new IllegalStateException("Payment has already been made for this service.");

        Payment payment = new Payment(serviceId, customerId, sr.getFinalCost(), paymentMethod);
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setPaymentDate(Timestamp.from(Instant.now()));
        paymentDao.createPayment(payment);

    }

    @Override
    public Payment getPaymentByServiceId(int serviceId) {
        return paymentDao.findByServiceId(serviceId);
    }
}