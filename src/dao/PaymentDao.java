// File: dao/PaymentDao.java
package dao;

import model.Payment;

public interface PaymentDao {

    void    createPayment(Payment payment);
    Payment findByServiceId(int serviceId);
    void    updatePaymentStatus(int paymentId, String status);
}