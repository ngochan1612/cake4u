package com.example.cake4u;

public class CartItem {
    private int id;
    private String name;
    private double price;
    private int quantity;
    private String imageUri;

    // --- THÊM BIẾN NÀY ĐỂ LƯU TRẠNG THÁI CHECKBOX ---
    private boolean isSelected;

    public CartItem(int id, String name, double price, int quantity, String imageUri) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.imageUri = imageUri;

        // Mặc định khi mới vào là chưa chọn
        this.isSelected = false;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getImageUri() { return imageUri; }

    // --- THÊM GETTER/SETTER CHO CHECKBOX ---
    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}