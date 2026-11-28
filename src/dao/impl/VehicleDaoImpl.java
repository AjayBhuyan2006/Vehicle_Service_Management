// File: dao/impl/VehicleDaoImpl.java
package dao.impl;

import config.DBConnection;
import dao.VehicleDao;
import model.Vehicle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDaoImpl implements VehicleDao {

    @Override
    public void addVehicle(Vehicle v) {
        String sql = "INSERT INTO vehicles (customer_id, vehicle_number, vehicle_type, vehicle_brand, vehicle_model) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, v.getCustomerId());
            ps.setString(2, v.getVehicleNumber());
            ps.setString(3, v.getVehicleType());
            ps.setString(4, v.getVehicleBrand());
            ps.setString(5, v.getVehicleModel());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error adding vehicle: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Vehicle> findByCustomerId(int customerId) {
        String sql = "SELECT * FROM vehicles WHERE customer_id = ? ORDER BY created_at DESC";
        List<Vehicle> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching vehicles: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Vehicle findById(int vehicleId) {
        String sql = "SELECT * FROM vehicles WHERE vehicle_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding vehicle: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Vehicle> findAll() {
        String sql = "SELECT * FROM vehicles ORDER BY created_at DESC";
        List<Vehicle> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all vehicles: " + e.getMessage(), e);
        }
        return list;
    }

    private Vehicle mapRow(ResultSet rs) throws SQLException {
        Vehicle v = new Vehicle();
        v.setVehicleId(rs.getInt("vehicle_id"));
        v.setCustomerId(rs.getInt("customer_id"));
        v.setVehicleNumber(rs.getString("vehicle_number"));
        v.setVehicleType(rs.getString("vehicle_type"));
        v.setVehicleBrand(rs.getString("vehicle_brand"));
        v.setVehicleModel(rs.getString("vehicle_model"));
        v.setCreatedAt(rs.getTimestamp("created_at"));
        return v;
    }
}