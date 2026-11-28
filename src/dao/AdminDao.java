// File: dao/AdminDao.java
package dao;

import model.Admin;

public interface AdminDao {

    Admin findByEmail(String email);
}