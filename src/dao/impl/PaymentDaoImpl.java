// File: dao/impl/PaymentDaoImpl.java
package dao.impl;

import config.DBConnection;
import dao.PaymentDao;
import model.Payment;

import java.sql.*;

public class PaymentDaoImpl implements PaymentDao {

    @Override
    public void createPayment(Payment p) {
        String sql = "INSERT INTO payments (service_id, customer_id, amount, payment_status, payment_date, payment_method) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, p.getServiceId());
            ps.setInt(2, p.getCustomerId());
            ps.setBigDecimal(3, p.getAmount());
            ps.setString(4, p.getPaymentStatus());
            ps.setTimestamp(5, p.getPaymentDate());
            ps.setString(6, p.getPaymentMethod());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error creating payment: " + e.getMessage(), e);
        }
    }

    @Override
    public Payment findByServiceId(int serviceId) {
        String sql = "SELECT * FROM payments WHERE service_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, serviceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding payment: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void updatePaymentStatus(int paymentId, String status) {
        String sql = "UPDATE payments SET payment_status = ? WHERE payment_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, paymentId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error updating payment status: " + e.getMessage(), e);
        }
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setPaymentId(rs.getInt("payment_id"));
        p.setServiceId(rs.getInt("service_id"));
        p.setCustomerId(rs.getInt("customer_id"));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setPaymentStatus(rs.getString("payment_status"));
        p.setPaymentDate(rs.getTimestamp("payment_date"));
        p.setPaymentMethod(rs.getString("payment_method"));
        return p;
    }
}