package com.systemdesign.order.service;

import com.systemdesign.order.client.ProductClient;
import com.systemdesign.order.model.Order;
import com.systemdesign.order.model.ProductResponse;
import com.systemdesign.order.repository.OrderRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private static final int SEED_COUNT = 500_000;

    private final OrderRepository repository;
    private final ProductClient productClient;

    public OrderService(OrderRepository repository, ProductClient productClient) {
        this.repository = repository;
        this.productClient = productClient;
    }

    public Order getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Order not found: " + id));
    }

    public List<Order> getAll(int page, int size) {
        return repository.findAll(PageRequest.of(page, size)).getContent();
    }

    public Order create(Long productId, int quantity) {
        // Calls product-service on every single POST — no cache, no resilience
        ProductResponse product = productClient.getProduct(productId);
        Order order = new Order(productId, product.getName(), quantity, product.getPrice() * quantity);
        return repository.save(order);
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seed() {
        if (repository.count() > 0) return;
        System.out.println("Seeding 500,000 orders...");
        List<Order> batch = new ArrayList<>(500);
        for (int i = 1; i <= SEED_COUNT; i++) {
            long productId = (i % 100_000) + 1;
            batch.add(new Order(productId, "Product " + productId, i % 10 + 1, (i % 990) + 10.0));
            if (batch.size() == 500) {
                repository.saveAll(batch);
                batch.clear();
            }
        }
        if (!batch.isEmpty()) repository.saveAll(batch);
        System.out.println("Seeding complete.");
    }
}
