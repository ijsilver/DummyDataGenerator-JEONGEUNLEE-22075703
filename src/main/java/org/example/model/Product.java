package org.example.model;

public class Product {
    private String id;
    private String name;
    private String category;
    private int price;
    private int stock;
    private String description;
    private String createdAt;

    public Product() {}

    public Product(String id, String name, String category, int price, int stock, String description, String createdAt) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.description = description;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getPrice() { return price; }
    public int getStock() { return stock; }
    public String getDescription() { return description; }
    public String getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return String.format("  ID: %-36s | 상품명: %-16s | 카테고리: %-10s | 가격: %,8d원 | 재고: %4d",
                id, name, category, price, stock);
    }
}
