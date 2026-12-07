package com.fooddelivery.domain;
import java.util.Comparator;
public class ByIdStrategy implements SortStrategy {
    public String name() { return "По ID"; }
    public Comparator<Delivery> comparator() { return Comparator.comparingInt(Delivery::id); }
}
