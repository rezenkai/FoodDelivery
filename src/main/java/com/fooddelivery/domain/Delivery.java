package com.fooddelivery.domain;

public record Delivery(int id, int dishId, String dish, int customerId,
                       String customer, String restaurant, int quantity, String status) {
    public boolean isDelivered() { return "Доставлен".equals(status); }
    public boolean matches(String query) {
        String q = query.toLowerCase(java.util.Locale.ROOT);
        return String.valueOf(id).contains(q) || dish.toLowerCase(java.util.Locale.ROOT).contains(q)
            || customer.toLowerCase(java.util.Locale.ROOT).contains(q)
            || restaurant.toLowerCase(java.util.Locale.ROOT).contains(q)
            || status.toLowerCase(java.util.Locale.ROOT).contains(q);
    }
}
