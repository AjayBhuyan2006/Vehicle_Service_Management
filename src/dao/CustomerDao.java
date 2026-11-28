// File: dao/CustomerDao.java
package dao;

import model.Customer;
import java.util.List;

public interface CustomerDao {

    void         register(Customer customer);
    Customer     findByEmail(String email);
    Customer     findById(int customerId);
    List<Customer> findAll();
}