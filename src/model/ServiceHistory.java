// File: model/ServiceHistory.java
package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class ServiceHistory {

    private int        historyId;
    private String     customerName;
    private String     customerMobile;
    private String     vehicleName;
    private String     mechanicName;
    private Timestamp  serviceRequestTime;
    private Timestamp  serviceCompletedTime;
    private Timestamp  paymentTime;
    private BigDecimal totalAmount;

    public ServiceHistory() {}

    public ServiceHistory(String customerName, String customerMobile, String vehicleName,
                          String mechanicName, Timestamp serviceRequestTime,
                          Timestamp serviceCompletedTime, Timestamp paymentTime,
                          BigDecimal totalAmount) {
        this.customerName        = customerName;
        this.customerMobile      = customerMobile;
        this.vehicleName         = vehicleName;
        this.mechanicName        = mechanicName;
        this.serviceRequestTime  = serviceRequestTime;
        this.serviceCompletedTime = serviceCompletedTime;
        this.paymentTime         = paymentTime;
        this.totalAmount         = totalAmount;
    }

    // Getters & Setters
    public int        getHistoryId()                              { return historyId; }
    public void       setHistoryId(int id)                        { this.historyId = id; }

    public String     getCustomerName()                           { return customerName; }
    public void       setCustomerName(String name)                { this.customerName = name; }

    public String     getCustomerMobile()                         { return customerMobile; }
    public void       setCustomerMobile(String mobile)            { this.customerMobile = mobile; }

    public String     getVehicleName()                            { return vehicleName; }
    public void       setVehicleName(String name)                 { this.vehicleName = name; }

    public String     getMechanicName()                           { return mechanicName; }
    public void       setMechanicName(String name)                { this.mechanicName = name; }

    public Timestamp  getServiceRequestTime()                     { return serviceRequestTime; }
    public void       setServiceRequestTime(Timestamp t)          { this.serviceRequestTime = t; }

    public Timestamp  getServiceCompletedTime()                   { return serviceCompletedTime; }
    public void       setServiceCompletedTime(Timestamp t)        { this.serviceCompletedTime = t; }

    public Timestamp  getPaymentTime()                            { return paymentTime; }
    public void       setPaymentTime(Timestamp t)                 { this.paymentTime = t; }

    public BigDecimal getTotalAmount()                            { return totalAmount; }
    public void       setTotalAmount(BigDecimal amount)           { this.totalAmount = amount; }

    @Override
    public String toString() {
        return String.format(
                "[%d] Customer: %s (%s) | Vehicle: %s | Mechanic: %s | Amount: %s | Paid: %s",
                historyId, customerName, customerMobile, vehicleName,
                mechanicName != null ? mechanicName : "N/A", totalAmount, paymentTime);
    }
}