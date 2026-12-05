package com.example.aquatech;

import java.util.Map;

public class ServiceRequestItemCalculator {

    public static int calculateTotalQuantity(Map<String, Integer> quantityMap) {
        if (quantityMap == null || quantityMap.isEmpty()) {
            return 0;
        }

        int total = 0;
        for (Integer qty : quantityMap.values()) {
            if (qty != null && qty > 0) {
                total += qty;
            }
        }
        return total;
    }

    public static String buildPartsSummary(Map<String, Integer> quantityMap) {
        if (quantityMap == null || quantityMap.isEmpty()) {
            return "No parts selected";
        }

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : quantityMap.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(entry.getKey()).append(" x").append(entry.getValue());
            }
        }

        return sb.length() > 0 ? sb.toString() : "No parts selected";
    }
}
