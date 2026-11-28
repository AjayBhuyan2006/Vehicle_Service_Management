// File: service/MechanicService.java
package service;

import model.Mechanic;
import java.util.List;

public interface MechanicService {

    void           addMechanic(String name, String mobile, String specialization);
    Mechanic       loginByMobile(String mobile);
    List<Mechanic> getAllMechanics();
    Mechanic       getMechanicById(int mechanicId);
}