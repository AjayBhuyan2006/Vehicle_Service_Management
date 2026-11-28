// File: dao/impl/AdminDaoImpl.java
package dao.impl;

import config.DBConnection;
import dao.AdminDao;
import model.Admin;

import java.sql.*;

public class AdminDaoImpl implements AdminDao {

    @Override
    public Admin findByEmail(String email) {
        String sql = "SELECT * FROM admins WHERE email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Admin admin = new Admin();
                    admin.setAdminId(rs.getInt("admin_id"));
                    admin.setName(rs.getString("name"));
                    admin.setEmail(rs.getString("email"));
                    admin.setPassword(rs.getString("password"));
                    return admin;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding admin: " + e.getMessage(), e);
        }
        return null;
    }
}