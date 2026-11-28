// File: dao/impl/ServiceHistoryDaoImpl.java
package dao.impl;

import config.DBConnection;
import dao.ServiceHistoryDao;
import model.ServiceHistory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceHistoryDaoImpl implements ServiceHistoryDao {

    @Override
    public List<ServiceHistory> findAll() {
        String sql = "SELECT * FROM service_history ORDER BY payment_time DESC";
        List<ServiceHistory> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching service history: " + e.getMessage(), e);
        }
        return list;
    }

    private ServiceHistory mapRow(ResultSet rs) throws SQLException {
        ServiceHistory h = new ServiceHistory();
        h.setHistoryId(rs.getInt("history_id"));
        h.setCustomerName(rs.getString("customer_name"));
        h.setCustomerMobile(rs.getString("customer_mobile"));
        h.setVehicleName(rs.getString("vehicle_name"));
        h.setMechanicName(rs.getString("mechanic_name"));
        h.setServiceRequestTime(rs.getTimestamp("service_request_time"));
        h.setServiceCompletedTime(rs.getTimestamp("service_completed_time"));
        h.setPaymentTime(rs.getTimestamp("payment_time"));
        h.setTotalAmount(rs.getBigDecimal("total_amount"));
        return h;
    }
}