// File: service/CustomerService.java
package service;

import model.Customer;
import java.util.List;

public interface CustomerService {

    void           register(String name, String mobile, String email, String password, String address);
    Customer       login(String email, String password);
    List<Customer> getAllCustomers();
}