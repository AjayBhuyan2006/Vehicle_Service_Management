// File: service/impl/MechanicServiceImpl.java
package service.impl;

import dao.MechanicDao;
import model.Mechanic;
import service.MechanicService;

import java.util.List;

public class MechanicServiceImpl implements MechanicService {

    private final MechanicDao mechanicDao;

    public MechanicServiceImpl(MechanicDao mechanicDao) {
        this.mechanicDao = mechanicDao;
    }

    @Override
    public void addMechanic(String name, String mobile, String specialization) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Mechanic name cannot be empty.");
        if (mobile == null || mobile.isBlank())
            throw new IllegalArgumentException("Mobile cannot be empty.");


        if (mechanicDao.findByMobile(mobile) != null)
            throw new IllegalArgumentException("A mechanic with this mobile already exists.");

        Mechanic mechanic = new Mechanic(name, mobile, specialization);
        mechanicDao.addMechanic(mechanic);
    }

    @Override
    public Mechanic loginByMobile(String mobile) {
        if (mobile == null || mobile.isBlank())
            throw new IllegalArgumentException("Mobile number is required.");

        Mechanic mechanic = mechanicDao.findByMobile(mobile);
        if (mechanic == null)
            throw new IllegalArgumentException("No mechanic found with this mobile number.");

        return mechanic;
    }

    @Override
    public List<Mechanic> getAllMechanics() {
        return mechanicDao.findAll();
    }

    @Override
    public Mechanic getMechanicById(int mechanicId) {
        return mechanicDao.findById(mechanicId);
    }
}