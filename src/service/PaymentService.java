// File: service/PaymentService.java
package service;

import model.Payment;

public interface PaymentService {

    void    makePayment(int serviceId, int customerId, String paymentMethod);
    Payment getPaymentByServiceId(int serviceId);
}
