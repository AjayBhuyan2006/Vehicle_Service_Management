// File: service/impl/CustomerServiceImpl.java
package service.impl;

import dao.CustomerDao;
import model.Customer;
import service.CustomerService;

import java.util.List;

public class CustomerServiceImpl implements CustomerService {

    private final CustomerDao customerDao;

    public CustomerServiceImpl(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    @Override
    public void register(String name, String mobile, String email, String password, String address) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name cannot be empty.");
        if (mobile == null || mobile.isBlank())
            throw new IllegalArgumentException("Mobile cannot be empty.");
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email cannot be empty.");
        if (password == null || password.length() < 4)
            throw new IllegalArgumentException("Password must be at least 4 characters.");


        if (customerDao.findByEmail(email) != null)
            throw new IllegalArgumentException("Email already registered. Please login.");

        Customer customer = new Customer(name, mobile, email, password, address);
        customerDao.register(customer);
    }

    @Override
    public Customer login(String email, String password) {
        if (email == null || password == null)
            throw new IllegalArgumentException("Email and password are required.");

        Customer customer = customerDao.findByEmail(email);

        if (customer == null || !customer.getPassword().equals(password))
            throw new IllegalArgumentException("Invalid email or password.");

        return customer;
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerDao.findAll();
    }
}