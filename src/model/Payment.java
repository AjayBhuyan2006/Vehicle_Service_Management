// File: model/Payment.java
package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Payment {

    private int        paymentId;
    private int        serviceId;
    private int        customerId;
    private BigDecimal amount;
    private String     paymentStatus;
    private Timestamp  paymentDate;
    private String     paymentMethod;

    public Payment() {}

    public Payment(int serviceId, int customerId, BigDecimal amount, String paymentMethod) {
        this.serviceId     = serviceId;
        this.customerId    = customerId;
        this.amount        = amount;
        this.paymentMethod = paymentMethod;
    }

    // Getters & Setters
    public int        getPaymentId()                         { return paymentId; }
    public void       setPaymentId(int id)                   { this.paymentId = id; }

    public int        getServiceId()                         { return serviceId; }
    public void       setServiceId(int id)                   { this.serviceId = id; }

    public int        getCustomerId()                        { return customerId; }
    public void       setCustomerId(int id)                  { this.customerId = id; }

    public BigDecimal getAmount()                            { return amount; }
    public void       setAmount(BigDecimal amount)           { this.amount = amount; }

    public String     getPaymentStatus()                     { return paymentStatus; }
    public void       setPaymentStatus(String status)        { this.paymentStatus = status; }

    public Timestamp  getPaymentDate()                       { return paymentDate; }
    public void       setPaymentDate(Timestamp date)         { this.paymentDate = date; }

    public String     getPaymentMethod()                     { return paymentMethod; }
    public void       setPaymentMethod(String method)        { this.paymentMethod = method; }

    @Override
    public String toString() {
        return String.format("[ID:%d] ServiceID:%d | Amount: %s | Status: %s | Method: %s | Date: %s",
                paymentId, serviceId, amount, paymentStatus, paymentMethod, paymentDate);
    }
}