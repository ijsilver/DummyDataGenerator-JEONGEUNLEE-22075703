package org.example.db;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import org.example.model.Order;
import org.example.model.Product;
import org.example.model.User;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class JsonDatabase {

    private final String dbPath;
    private final Gson gson;

    private static final String KEY_USERS = "users";
    private static final String KEY_PRODUCTS = "products";
    private static final String KEY_ORDERS = "orders";

    public JsonDatabase(String dbPath) {
        this.dbPath = dbPath;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        initDb();
    }

    private void initDb() {
        File file = new File(dbPath);
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                JsonObject root = new JsonObject();
                root.add(KEY_USERS, new JsonArray());
                root.add(KEY_PRODUCTS, new JsonArray());
                root.add(KEY_ORDERS, new JsonArray());
                write(root);
            } catch (Exception e) {
                throw new RuntimeException("DB 초기화 실패: " + e.getMessage());
            }
        }
    }

    private JsonObject read() {
        try {
            String content = Files.readString(Paths.get(dbPath), StandardCharsets.UTF_8);
            return JsonParser.parseString(content).getAsJsonObject();
        } catch (Exception e) {
            throw new RuntimeException("DB 읽기 실패: " + e.getMessage());
        }
    }

    private void write(JsonObject root) {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(dbPath), StandardCharsets.UTF_8)) {
            gson.toJson(root, writer);
        } catch (Exception e) {
            throw new RuntimeException("DB 쓰기 실패: " + e.getMessage());
        }
    }

    // ── Users ──────────────────────────────────────────────────────────────

    public void saveUsers(List<User> users) {
        JsonObject root = read();
        Type type = new TypeToken<List<User>>() {}.getType();
        JsonArray existing = root.getAsJsonArray(KEY_USERS);
        for (User u : users) {
            existing.add(gson.toJsonTree(u));
        }
        root.add(KEY_USERS, existing);
        write(root);
    }

    public List<User> findAllUsers() {
        JsonObject root = read();
        Type type = new TypeToken<List<User>>() {}.getType();
        return gson.fromJson(root.getAsJsonArray(KEY_USERS), type);
    }

    public void clearUsers() {
        JsonObject root = read();
        root.add(KEY_USERS, new JsonArray());
        write(root);
    }

    // ── Products ───────────────────────────────────────────────────────────

    public void saveProducts(List<Product> products) {
        JsonObject root = read();
        JsonArray existing = root.getAsJsonArray(KEY_PRODUCTS);
        for (Product p : products) {
            existing.add(gson.toJsonTree(p));
        }
        root.add(KEY_PRODUCTS, existing);
        write(root);
    }

    public List<Product> findAllProducts() {
        JsonObject root = read();
        Type type = new TypeToken<List<Product>>() {}.getType();
        return gson.fromJson(root.getAsJsonArray(KEY_PRODUCTS), type);
    }

    public void clearProducts() {
        JsonObject root = read();
        root.add(KEY_PRODUCTS, new JsonArray());
        write(root);
    }

    // ── Orders ─────────────────────────────────────────────────────────────

    public void saveOrders(List<Order> orders) {
        JsonObject root = read();
        JsonArray existing = root.getAsJsonArray(KEY_ORDERS);
        for (Order o : orders) {
            existing.add(gson.toJsonTree(o));
        }
        root.add(KEY_ORDERS, existing);
        write(root);
    }

    public List<Order> findAllOrders() {
        JsonObject root = read();
        Type type = new TypeToken<List<Order>>() {}.getType();
        return gson.fromJson(root.getAsJsonArray(KEY_ORDERS), type);
    }

    public void clearOrders() {
        JsonObject root = read();
        root.add(KEY_ORDERS, new JsonArray());
        write(root);
    }

    // ── Utils ──────────────────────────────────────────────────────────────

    public void clearAll() {
        JsonObject root = new JsonObject();
        root.add(KEY_USERS, new JsonArray());
        root.add(KEY_PRODUCTS, new JsonArray());
        root.add(KEY_ORDERS, new JsonArray());
        write(root);
    }

    public String getDbPath() {
        return Paths.get(dbPath).toAbsolutePath().toString();
    }

    public DbStats getStats() {
        JsonObject root = read();
        return new DbStats(
                root.getAsJsonArray(KEY_USERS).size(),
                root.getAsJsonArray(KEY_PRODUCTS).size(),
                root.getAsJsonArray(KEY_ORDERS).size()
        );
    }

    public record DbStats(int users, int products, int orders) {}
}
