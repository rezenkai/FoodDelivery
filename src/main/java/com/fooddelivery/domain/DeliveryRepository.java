package com.fooddelivery.domain;

import java.sql.SQLException;
import java.util.List;

public interface DeliveryRepository {
    List<Delivery> findAll() throws SQLException;
    void add(int dishId, int customerId, int quantity, String status) throws SQLException;
    boolean update(int id, int dishId, int customerId, int quantity, String status) throws SQLException;
    boolean delete(int id) throws SQLException;
}
