// File: dao/impl/MechanicDaoImpl.java
package dao.impl;

import config.DBConnection;
import dao.MechanicDao;
import model.Mechanic;

import java.beans.JavaBean;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MechanicDaoImpl implements MechanicDao {

    @Override
    public void addMechanic(Mechanic m) {
        String sql = "INSERT INTO mechanics (name, mobile, specialization) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, m.getName());
            ps.setString(2, m.getMobile());
            ps.setString(3, m.getSpecialization());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error adding mechanic: " + e.getMessage(), e);
        }
    }

    @Override
    public Mechanic findById(int mechanicId) {
        String sql = "SELECT * FROM mechanics WHERE mechanic_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {


            // try(db con()r){
                    // db con()
            // }c
            //

            ps.setInt(1, mechanicId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {



            //System.out.println();
            throw new RuntimeException("Error finding mechanic: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public Mechanic findByMobile(String mobile) {
        String sql = "SELECT * FROM mechanics WHERE mobile = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, mobile);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding mechanic by mobile: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Mechanic> findAll() {
        String sql = "SELECT * FROM mechanics ORDER BY created_at DESC";
        List<Mechanic> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all mechanics: " + e.getMessage(), e);
        }
        return list;
        
    }

    private Mechanic mapRow(ResultSet rs) throws SQLException {
        Mechanic m = new Mechanic();
        m.setMechanicId(rs.getInt("mechanic_id"));
        m.setName(rs.getString("name"));
        m.setMobile(rs.getString("mobile"));
        m.setSpecialization(rs.getString("specialization"));
        m.setCreatedAt(rs.getTimestamp("created_at"));
        return m;
    }
}