package com.systemdesign.product.service;

import com.systemdesign.product.model.Product;
import com.systemdesign.product.repository.ProductRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private static final String[] CATEGORIES = {"Electronics", "Clothing", "Books", "Sports", "Home", "Toys", "Food", "Automotive"};
    private static final int SEED_COUNT = 100_000;

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public Product getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Product not found: " + id));
    }

    public List<Product> getAll(int page, int size) {
        // No pagination abstraction — raw offset query, gets slower as offset grows
        return repository.findAll(
            org.springframework.data.domain.PageRequest.of(page, size)
        ).getContent();
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seed() {
        if (repository.count() > 0) return;
        System.out.println("Seeding 100,000 products...");
        List<Product> batch = new ArrayList<>(500);
        for (int i = 1; i <= SEED_COUNT; i++) {
            String category = CATEGORIES[i % CATEGORIES.length];
            batch.add(new Product(
                category + " Product " + i,
                category,
                10.0 + (i % 990),
                i % 500
            ));
            if (batch.size() == 500) {
                repository.saveAll(batch);
                batch.clear();
            }
        }
        if (!batch.isEmpty()) repository.saveAll(batch);
        System.out.println("Seeding complete.");
    }
}
