package com.Final_Assessment.com.Service;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class DeliveryService {

    private static final Map<String, Double> productWeight = new HashMap<>();
    private static final Map<String, String> productWarehouse = new HashMap<>();
    private static final Map<String, Map<String, Double>> distances = new HashMap<>();

    static {
        // C1 stocks
        productWeight.put("A", 3.0); productWarehouse.put("A", "C1");
        productWeight.put("B", 2.0); productWarehouse.put("B", "C1");
        productWeight.put("C", 8.0); productWarehouse.put("C", "C1");
        // C2 stocks
        productWeight.put("D", 12.0); productWarehouse.put("D", "C2");
        productWeight.put("E", 25.0); productWarehouse.put("E", "C2");
        productWeight.put("F", 15.0); productWarehouse.put("F", "C2");
        // C3 stocks
        productWeight.put("G", 0.5); productWarehouse.put("G", "C3");
        productWeight.put("H", 1.0); productWarehouse.put("H", "C3");
        productWeight.put("I", 2.0); productWarehouse.put("I", "C3");

        // Distance matrix
        distances.put("C1", Map.of("L1", 4.0, "C2", 2.5, "C3", 3.0));
        distances.put("C2", Map.of("L1", 3.0, "C1", 2.5, "C3", 3.0));
        distances.put("C3", Map.of("L1", 2.0, "C1", 3.0, "C2", 3.0));
        distances.put("L1", Map.of("C1", 4.0, "C2", 3.0, "C3", 2.0));
    }

    private double calculateCost(double distance, double weight) {
        if (weight <= 0) return 0;
        int blocks = (int) Math.ceil(weight / 5.0);
        return distance * (10 + (blocks - 1) * 8);
    }

    public double calculateMinCost(Map<String, Integer> order) {
        // Map each warehouse to total weight needed
        Map<String, Double> warehouseWeights = new HashMap<>();
        for (Map.Entry<String, Integer> entry : order.entrySet()) {
            String product = entry.getKey();
            int qty = entry.getValue();
            if (qty > 0 && productWeight.containsKey(product)) {
                String warehouse = productWarehouse.get(product);
                warehouseWeights.put(warehouse,
                        warehouseWeights.getOrDefault(warehouse, 0.0) + qty * productWeight.get(product));
            }
        }

        List<String> warehouses = new ArrayList<>(warehouseWeights.keySet());

        if (warehouses.isEmpty()) {
            return 0; // No products to deliver
        }

        // Generate all permutations of warehouses to find minimal route
        List<List<String>> permutations = new ArrayList<>();
        permute(warehouses, 0, permutations);

        double minCost = Double.MAX_VALUE;

        for (List<String> route : permutations) {
            double cost = calculateRouteCost(route, warehouseWeights);
            minCost = Math.min(minCost, cost);
        }

        return minCost;
    }

    private double calculateRouteCost(List<String> route, Map<String, Double> warehouseWeights) {
        double totalCost = 0;
        String currentLocation = "L1";

        // For each warehouse in the route
        for (String warehouse : route) {
            double weight = warehouseWeights.getOrDefault(warehouse, 0.0);

            // Travel from current location to warehouse
            totalCost += calculateCost(distances.get(currentLocation).get(warehouse), 0);
            // Travel back from warehouse to L1 with load
            totalCost += calculateCost(distances.get(warehouse).get("L1"), weight);
            currentLocation = "L1"; // After delivery, vehicle is at L1
        }

        return totalCost;
    }

    private void permute(List<String> arr, int l, List<List<String>> result) {
        if (l == arr.size() - 1) {
            result.add(new ArrayList<>(arr));
            return;
        }
        for (int i = l; i < arr.size(); i++) {
            Collections.swap(arr, l, i);
            permute(arr, l + 1, result);
            Collections.swap(arr, l, i);
        }
    }
}