// File: model/Mechanic.java
package model;

import java.sql.Timestamp;

public class Mechanic {

    private int       mechanicId;
    private String    name;
    private String    mobile;
    private String    specialization;
    private Timestamp createdAt;

    public Mechanic() {}

    public Mechanic(String name, String mobile, String specialization) {
        this.name           = name;
        this.mobile         = mobile;
        this.specialization = specialization;
    }

    // Getters & Setters
    public int       getMechanicId()                      { return mechanicId; }
    public void      setMechanicId(int id)                { this.mechanicId = id; }

    public String    getName()                            { return name; }
    public void      setName(String name)                 { this.name = name; }

    public String    getMobile()                          { return mobile; }
    public void      setMobile(String mobile)             { this.mobile = mobile; }

    public String    getSpecialization()                  { return specialization; }
    public void      setSpecialization(String spec)       { this.specialization = spec; }

    public Timestamp getCreatedAt()                       { return createdAt; }
    public void      setCreatedAt(Timestamp t)            { this.createdAt = t; }

    @Override
    public String toString() {
        return String.format("[%d] %s | Mobile: %s | Specialization: %s",
                mechanicId, name, mobile, specialization);
    }
}
