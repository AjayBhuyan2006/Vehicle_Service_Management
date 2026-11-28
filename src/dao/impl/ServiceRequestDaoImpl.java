// File: dao/impl/ServiceRequestDaoImpl.java
package dao.impl;

import config.DBConnection;
import dao.ServiceRequestDao;
import model.ServiceRequest;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceRequestDaoImpl implements ServiceRequestDao {

    @Override
    public void createRequest(ServiceRequest sr) {
        String sql = "INSERT INTO service_requests (customer_id, vehicle_id, service_type, problem_desc, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, sr.getCustomerId());
            ps.setInt(2, sr.getVehicleId());
            ps.setString(3, sr.getServiceType());
            ps.setString(4, sr.getProblemDesc());
            ps.setString(5, "REQUESTED");
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error creating service request: " + e.getMessage(), e);
        }
    }

    @Override
    public ServiceRequest findById(int serviceId) {
        String sql = "SELECT * FROM service_requests WHERE service_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, serviceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding service request: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<ServiceRequest> findByCustomerId(int customerId) {
        String sql = "SELECT * FROM service_requests WHERE customer_id = ? ORDER BY requested_at DESC";
        List<ServiceRequest> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching customer requests: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<ServiceRequest> findByMechanicId(int mechanicId) {
        String sql = "SELECT * FROM service_requests WHERE mechanic_id = ? ORDER BY requested_at DESC";
        List<ServiceRequest> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, mechanicId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching mechanic jobs: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<ServiceRequest> findAll() {
        String sql = "SELECT * FROM service_requests ORDER BY requested_at DESC";
        List<ServiceRequest> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all service requests: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void updateStatus(int serviceId, String newStatus) {
        String sql = "UPDATE service_requests SET status = ? WHERE service_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, serviceId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error updating service status: " + e.getMessage(), e);
        }
    }

    @Override
    public void assignMechanic(int serviceId, int mechanicId) {
        String sql = "UPDATE service_requests SET mechanic_id = ?, status = 'ASSIGNED' WHERE service_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, mechanicId);
            ps.setInt(2, serviceId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error assigning mechanic: " + e.getMessage(), e);
        }
    }

    @Override
    public void setEstimatedCost(int serviceId, BigDecimal cost) {
        String sql = "UPDATE service_requests SET estimated_cost = ? WHERE service_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, cost);
            ps.setInt(2, serviceId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error setting estimated cost: " + e.getMessage(), e);
        }
    }

    @Override
    public void setFinalCost(int serviceId, BigDecimal cost) {
        String sql = "UPDATE service_requests SET final_cost = ? WHERE service_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, cost);
            ps.setInt(2, serviceId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error setting final cost: " + e.getMessage(), e);
        }
    }

    private ServiceRequest mapRow(ResultSet rs) throws SQLException {
        ServiceRequest sr = new ServiceRequest();
        sr.setServiceId(rs.getInt("service_id"));
        sr.setCustomerId(rs.getInt("customer_id"));
        sr.setVehicleId(rs.getInt("vehicle_id"));
        sr.setMechanicId(rs.getInt("mechanic_id"));
        sr.setServiceType(rs.getString("service_type"));
        sr.setProblemDesc(rs.getString("problem_desc"));
        sr.setStatus(rs.getString("status"));
        sr.setEstimatedCost(rs.getBigDecimal("estimated_cost"));
        sr.setFinalCost(rs.getBigDecimal("final_cost"));
        sr.setRequestedAt(rs.getTimestamp("requested_at"));
        sr.setCompletedAt(rs.getTimestamp("completed_at"));
        return sr;
    }
}