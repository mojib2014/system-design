package com.systemdesign.order.controller;

import com.systemdesign.order.model.Order;
import com.systemdesign.order.service.OrderService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Value("${order.instance.id:local}")
    private String instanceId;

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("order", service.getById(id), "servedBy", instanceId));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(Map.of("orders", service.getAll(page, size), "servedBy", instanceId));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            @RequestParam Long productId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(Map.of("order", service.create(productId, quantity), "servedBy", instanceId));
    }
}
