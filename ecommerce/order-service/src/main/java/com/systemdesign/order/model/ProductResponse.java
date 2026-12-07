package com.systemdesign.order.model;

public class ProductResponse {
    private Long id;
    private String name;
    private double price;
    private int stock;

    public Long getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
}
