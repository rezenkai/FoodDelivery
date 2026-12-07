package com.fooddelivery.domain;
import java.util.Comparator;
public interface SortStrategy {
    String name();
    Comparator<Delivery> comparator();
}
