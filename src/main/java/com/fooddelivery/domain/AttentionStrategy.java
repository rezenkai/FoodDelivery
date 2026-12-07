package com.fooddelivery.domain;
import java.util.Comparator;
public class AttentionStrategy implements SortStrategy {
    public String name() { return "Сначала требующие внимания"; }
    public Comparator<Delivery> comparator() {
        return Comparator.comparingInt((Delivery d) -> switch (d.status()) {
            case "Новый" -> 0;
            case "В пути" -> 1;
            case "Доставлен" -> 2;
            default -> 3;
        }).thenComparing(Comparator.comparingInt(Delivery::quantity).reversed())
          .thenComparingInt(Delivery::id);
    }
}
