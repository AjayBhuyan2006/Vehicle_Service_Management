

package model;

import java.sql.Timestamp;

public class Customer {

    private int       customerId;
    private String    name;
    private String    mobile;
    private String    email;
    private String    password;
    private String    address;
    private Timestamp createdAt;

    public Customer() {}

    public Customer(String name, String mobile, String email, String password, String address) {
        this.name     = name;
        this.mobile   = mobile;
        this.email    = email;
        this.password = password;
        this.address  = address;
    }

    // Getters & Setters
    public int       getCustomerId()              { return customerId; }
    public void      setCustomerId(int id)        { this.customerId = id; }

    public String    getName()                    { return name; }
    public void      setName(String name)         { this.name = name; }

    public String    getMobile()                  { return mobile; }
    public void      setMobile(String mobile)     { this.mobile = mobile; }

    public String    getEmail()                   { return email; }
    public void      setEmail(String email)       { this.email = email; }

    public String    getPassword()                { return password; }
    public void      setPassword(String password) { this.password = password; }

    public String    getAddress()                 { return address; }
    public void      setAddress(String address)   { this.address = address; }

    public Timestamp getCreatedAt()               { return createdAt; }
    public void      setCreatedAt(Timestamp t)    { this.createdAt = t; }

    @Override
    public String toString() {
        return String.format("[%d] %s | Mobile: %s | Email: %s | Address: %s",
                customerId, name, mobile, email, address);
    }
}