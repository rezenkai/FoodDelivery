package com.fooddelivery.presentation;

import com.fooddelivery.application.DeliveryService;
import com.fooddelivery.infrastructure.JdbcDeliveryRepository;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DeliveryService service = new DeliveryService(new JdbcDeliveryRepository());
            Dashboard dashboard = new Dashboard(service);
            dashboard.setVisible(true);
        });
    }
}
