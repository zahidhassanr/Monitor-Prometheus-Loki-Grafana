package com.example.oteldemo.controller;

import com.example.oteldemo.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** POST /api/orders – place a single (simulated) order */
    @PostMapping("/orders")
    public ResponseEntity<Map<String, Object>> placeOrder() {
        var result = orderService.placeOrder();
        return ResponseEntity.ok(Map.of(
                "orderId",       result.orderId(),
                "category",      result.category(),
                "processingMs",  result.processingMs(),
                "amountCents",   result.amountCents()
        ));
    }

    /** GET /api/health – simple liveness check */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }

    /**
     * Background scheduler: fire 1–5 random orders every 5 seconds so Grafana
     * dashboards show activity without requiring manual HTTP calls.
     */
    @Scheduled(fixedDelay = 5_000)
    public void simulateLoad() {
        int count = 1 + (int) (Math.random() * 5);
        for (int i = 0; i < count; i++) {
            orderService.placeOrder();
        }
    }
}
