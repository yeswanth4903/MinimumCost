package com.Final_Assessment.com.Controller;

import com.Final_Assessment.com.DTO.OrderRequest;
import com.Final_Assessment.com.Service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class DeliveryController {

    @Autowired
    private DeliveryService deliveryService;

    @PostMapping("/calculate-cost")
    public Map<String, Double> calculateCost(@RequestBody OrderRequest orderRequest) {
        double minCost = deliveryService.calculateMinCost(orderRequest.getProducts());
        return Map.of("minimumCost", minCost);
    }
}