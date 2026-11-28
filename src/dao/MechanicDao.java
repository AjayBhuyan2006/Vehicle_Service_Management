// File: dao/MechanicDao.java
package dao;

import model.Mechanic;
import java.util.List;

public interface MechanicDao {

    void           addMechanic(Mechanic mechanic);
    Mechanic       findById(int mechanicId);
    Mechanic       findByMobile(String mobile);
    List<Mechanic> findAll();
}