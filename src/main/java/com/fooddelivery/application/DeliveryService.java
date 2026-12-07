package com.fooddelivery.application;

import com.fooddelivery.domain.*;
import java.sql.SQLException;
import java.util.*;

public class DeliveryService {
    private final DeliveryRepository repository;
    public DeliveryService(DeliveryRepository repository) { this.repository = Objects.requireNonNull(repository); }

    public List<Delivery> load(String search, SortStrategy strategy) throws SQLException {
        String term = search == null ? "" : search.strip();
        List<Delivery> result = new ArrayList<>();
        for (Delivery d : repository.findAll()) {
            if (term.isEmpty() || d.matches(term)) result.add(d);
        }
        result.sort(strategy.comparator()); // Strategy: switching sorting rules
        return result;
    }

    public DeliverySummary summarize(List<Delivery> deliveries) {
        Map<String, Integer> byStatus = new LinkedHashMap<>();
        Set<String> restaurants = new HashSet<>();
        int delivered = 0;
        for (Delivery d : deliveries) {
            byStatus.merge(d.status(), 1, Integer::sum);
            restaurants.add(d.restaurant());
            if (d.isDelivered()) delivered++;
        }
        return new DeliverySummary(deliveries.size(), delivered,
                Set.copyOf(restaurants), Map.copyOf(byStatus));
    }

    public void add(int dish, int customer, int quantity, String status) throws SQLException {
        validate(dish, customer, quantity, status);
        repository.add(dish, customer, quantity, status);
    }
    public boolean edit(int id, int dish, int customer, int quantity, String status) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("ID доставки должен быть положительным");
        validate(dish, customer, quantity, status);
        return repository.update(id, dish, customer, quantity, status);
    }
    public boolean delete(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("ID доставки должен быть положительным");
        return repository.delete(id);
    }
    private void validate(int dish, int customer, int quantity, String status) {
        if (dish <= 0 || customer <= 0 || quantity <= 0)
            throw new IllegalArgumentException("Все числа должны быть больше нуля");
        if (!List.of("Новый", "В пути", "Доставлен").contains(status))
            throw new IllegalArgumentException("Недопустимый статус доставки");
    }
}
