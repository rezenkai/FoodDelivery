package com.fooddelivery.infrastructure;

import com.fooddelivery.domain.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcDeliveryRepository implements DeliveryRepository {
    public List<Delivery> findAll() throws SQLException {
        String sql = """
            SELECT d.id, d.dish_id, b.name AS dish, d.customer_id,
                   c.name AS customer, r.name AS restaurant, d.quantity, d.status
            FROM deliveries d JOIN dishes b ON d.dish_id = b.id
            JOIN customers c ON d.customer_id = c.id
            JOIN restaurants r ON b.restaurant_id = r.id
            ORDER BY d.id
            """;
        List<Delivery> result = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(new Delivery(
                rs.getInt("id"), rs.getInt("dish_id"), rs.getString("dish"),
                rs.getInt("customer_id"), rs.getString("customer"),
                rs.getString("restaurant"), rs.getInt("quantity"), rs.getString("status")));
        }
        return result;
    }
    public void add(int dishId, int customerId, int quantity, String status) throws SQLException {
        String sql = "INSERT INTO deliveries(dish_id, customer_id, quantity, status) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dishId); ps.setInt(2, customerId);
            ps.setInt(3, quantity); ps.setString(4, status);
            ps.executeUpdate();
        }
    }
    public boolean update(int id, int dishId, int customerId, int quantity, String status) throws SQLException {
        String sql = "UPDATE deliveries SET dish_id=?, customer_id=?, quantity=?, status=? WHERE id=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dishId); ps.setInt(2, customerId); ps.setInt(3, quantity);
            ps.setString(4, status); ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        }
    }
    public boolean delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM deliveries WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
