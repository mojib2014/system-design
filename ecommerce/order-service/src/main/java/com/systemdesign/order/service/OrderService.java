package com.systemdesign.order.service;

import com.systemdesign.order.client.ProductClient;
import com.systemdesign.order.model.Order;
import com.systemdesign.order.model.ProductResponse;
import com.systemdesign.order.repository.OrderRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private static final int SEED_COUNT = 500_000;
    private static final String ORDER_PAGE_KEY = "orders:page:%d:size:%d";

    private final OrderRepository repository;
    private final ProductClient productClient;
    private final RedisTemplate<String, Object> redisTemplate;

    public OrderService(OrderRepository repository, ProductClient productClient,
                        RedisTemplate<String, Object> redisTemplate) {
        this.repository = repository;
        this.productClient = productClient;
        this.redisTemplate = redisTemplate;
    }

    @Cacheable(value = "orders", key = "#id")
    public Order getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Order not found: " + id));
    }

    // Manual cache-aside — @Cacheable doesn't handle List<> generics well with Redis
    @SuppressWarnings("unchecked")
    public List<Order> getAll(int page, int size) {
        String key = String.format(ORDER_PAGE_KEY, page, size);
        List<Order> cached = (List<Order>) redisTemplate.opsForValue().get(key);
        if (cached != null) return cached;

        List<Order> orders = repository.findAll(PageRequest.of(page, size)).getContent();
        redisTemplate.opsForValue().set(key, orders, Duration.ofSeconds(30));
        return orders;
    }

    public Order create(Long productId, int quantity) {
        ProductResponse product = productClient.getProduct(productId);
        Order order = new Order(productId, product.getName(), quantity, product.getPrice() * quantity);
        return repository.save(order);
    }

    @Async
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
