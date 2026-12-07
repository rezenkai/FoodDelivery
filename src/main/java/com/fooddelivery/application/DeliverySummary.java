package com.fooddelivery.application;
import java.util.Map;
import java.util.Set;
public record DeliverySummary(int total, int delivered, Set<String> restaurants,
                              Map<String, Integer> byStatus) { }
