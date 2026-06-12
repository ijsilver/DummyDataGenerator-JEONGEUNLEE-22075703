package org.example.model;

public class User {
    private String id;
    private String name;
    private String email;
    private String phone;
    private int age;
    private String address;
    private String createdAt;

    public User() {}

    public User(String id, String name, String email, String phone, int age, String address, String createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.age = age;
        this.address = address;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public int getAge() { return age; }
    public String getAddress() { return address; }
    public String getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return String.format("  ID: %-36s | 이름: %-8s | 나이: %3d | 이메일: %-30s | 전화: %s",
                id, name, age, email, phone);
    }
}
