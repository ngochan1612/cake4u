package com.example.cake4u;

public class Product {
    private int id;
    private String name;
    private String description;
    private double price;
    private String category;
    private String imageUri; // Đổi thành String

    public Product(int id, String name, String description, double price, String category, String imageUri) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.imageUri = imageUri;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    public String getImageUri() { return imageUri; } // Getter mới
}