package org.example.model;

public class Order {
    private String id;
    private String userId;
    private String productId;
    private String productName;
    private String userName;
    private int quantity;
    private int totalPrice;
    private String status;
    private String createdAt;

    public Order() {}

    public Order(String id, String userId, String productId, String productName,
                 String userName, int quantity, int totalPrice, String status, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.productName = productName;
        this.userName = userName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getUserName() { return userName; }
    public int getQuantity() { return quantity; }
    public int getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return String.format("  ID: %-36s | 구매자: %-8s | 상품: %-16s | 수량: %3d | 합계: %,9d원 | 상태: %s",
                id, userName, productName, quantity, totalPrice, status);
    }
}
