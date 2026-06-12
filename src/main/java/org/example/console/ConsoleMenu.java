package org.example.console;

import org.example.db.JsonDatabase;
import org.example.generator.DummyDataGenerator;
import org.example.model.Order;
import org.example.model.Product;
import org.example.model.User;

import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {

    private final JsonDatabase db;
    private final DummyDataGenerator generator;
    private final Scanner scanner;

    private static final String LINE = "─".repeat(80);
    private static final String DOUBLE_LINE = "═".repeat(80);

    public ConsoleMenu(JsonDatabase db) {
        this.db = db;
        this.generator = new DummyDataGenerator();
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        printBanner();
        while (true) {
            printMainMenu();
            String input = prompt("메뉴 선택").trim();
            switch (input) {
                case "1" -> menuGenerate();
                case "2" -> menuView();
                case "3" -> menuDelete();
                case "4" -> printDbInfo();
                case "0" -> {
                    println("\n  프로그램을 종료합니다. 감사합니다!");
                    return;
                }
                default -> println("  [!] 올바른 메뉴 번호를 입력해주세요.");
            }
        }
    }

    // ── 메인 메뉴 ─────────────────────────────────────────────────────────

    private void printMainMenu() {
        JsonDatabase.DbStats stats = db.getStats();
        println("");
        println(DOUBLE_LINE);
        println("  DUMMY DATA GENERATOR");
        println(LINE);
        println(String.format("  현재 DB 상태 → User: %d개  |  Product: %d개  |  Order: %d개",
                stats.users(), stats.products(), stats.orders()));
        println(LINE);
        println("  1. 데이터 생성");
        println("  2. 데이터 조회");
        println("  3. 데이터 삭제");
        println("  4. DB 파일 정보");
        println("  0. 종료");
        println(DOUBLE_LINE);
    }

    // ── 1. 생성 ───────────────────────────────────────────────────────────

    private void menuGenerate() {
        println("");
        println("  ▶ 데이터 생성");
        println(LINE);
        println("  1. User  생성");
        println("  2. Product 생성");
        println("  3. Order 생성  (User/Product 필요)");
        println("  4. 전체 생성   (User → Product → Order 순)");
        println("  0. 뒤로");
        println(LINE);

        switch (prompt("선택").trim()) {
            case "1" -> generateUsers();
            case "2" -> generateProducts();
            case "3" -> generateOrders();
            case "4" -> generateAll();
            case "0" -> {}
            default -> println("  [!] 올바른 번호를 입력해주세요.");
        }
    }

    private void generateUsers() {
        int count = askCount("User");
        if (count <= 0) return;
        List<User> users = generator.generateUsers(count);
        db.saveUsers(users);
        println(String.format("  [OK] User %d명 생성 완료 → DB 저장 완료", count));
    }

    private void generateProducts() {
        int count = askCount("Product");
        if (count <= 0) return;
        List<Product> products = generator.generateProducts(count);
        db.saveProducts(products);
        println(String.format("  [OK] Product %d개 생성 완료 → DB 저장 완료", count));
    }

    private void generateOrders() {
        List<User> users = db.findAllUsers();
        List<Product> products = db.findAllProducts();
        if (users.isEmpty() || products.isEmpty()) {
            println("  [!] Order 생성 전에 User 와 Product 를 먼저 생성해주세요.");
            return;
        }
        int count = askCount("Order");
        if (count <= 0) return;
        try {
            List<Order> orders = generator.generateOrders(count, users, products);
            db.saveOrders(orders);
            println(String.format("  [OK] Order %d건 생성 완료 → DB 저장 완료", count));
        } catch (IllegalStateException e) {
            println("  [!] " + e.getMessage());
        }
    }

    private void generateAll() {
        int userCount = askCount("User");
        if (userCount <= 0) return;
        int productCount = askCount("Product");
        if (productCount <= 0) return;
        int orderCount = askCount("Order");
        if (orderCount <= 0) return;

        println("");
        List<User> users = generator.generateUsers(userCount);
        db.saveUsers(users);
        println(String.format("  [1/3] User %d명 생성 완료", userCount));

        List<Product> products = generator.generateProducts(productCount);
        db.saveProducts(products);
        println(String.format("  [2/3] Product %d개 생성 완료", productCount));

        List<Order> orders = generator.generateOrders(orderCount, users, products);
        db.saveOrders(orders);
        println(String.format("  [3/3] Order %d건 생성 완료", orderCount));

        println(String.format("\n  [OK] 전체 생성 완료! (총 %d건 → DB 저장)", userCount + productCount + orderCount));
    }

    // ── 2. 조회 ───────────────────────────────────────────────────────────

    private void menuView() {
        println("");
        println("  ▶ 데이터 조회");
        println(LINE);
        println("  1. User  목록");
        println("  2. Product 목록");
        println("  3. Order 목록");
        println("  0. 뒤로");
        println(LINE);

        switch (prompt("선택").trim()) {
            case "1" -> viewUsers();
            case "2" -> viewProducts();
            case "3" -> viewOrders();
            case "0" -> {}
            default -> println("  [!] 올바른 번호를 입력해주세요.");
        }
    }

    private void viewUsers() {
        List<User> list = db.findAllUsers();
        println("");
        println(String.format("  ── User 목록 (%d명) ──", list.size()));
        if (list.isEmpty()) {
            println("  (데이터 없음)");
            return;
        }
        int page = askPage();
        paginate(list.stream().map(Object::toString).toList(), page);
    }

    private void viewProducts() {
        List<Product> list = db.findAllProducts();
        println("");
        println(String.format("  ── Product 목록 (%d개) ──", list.size()));
        if (list.isEmpty()) {
            println("  (데이터 없음)");
            return;
        }
        int page = askPage();
        paginate(list.stream().map(Object::toString).toList(), page);
    }

    private void viewOrders() {
        List<Order> list = db.findAllOrders();
        println("");
        println(String.format("  ── Order 목록 (%d건) ──", list.size()));
        if (list.isEmpty()) {
            println("  (데이터 없음)");
            return;
        }
        int page = askPage();
        paginate(list.stream().map(Object::toString).toList(), page);
    }

    // ── 3. 삭제 ───────────────────────────────────────────────────────────

    private void menuDelete() {
        println("");
        println("  ▶ 데이터 삭제");
        println(LINE);
        println("  1. User  전체 삭제");
        println("  2. Product 전체 삭제");
        println("  3. Order 전체 삭제");
        println("  4. 전체 데이터 삭제  ⚠");
        println("  0. 뒤로");
        println(LINE);

        switch (prompt("선택").trim()) {
            case "1" -> confirmAndDelete("User", db::clearUsers);
            case "2" -> confirmAndDelete("Product", db::clearProducts);
            case "3" -> confirmAndDelete("Order", db::clearOrders);
            case "4" -> confirmAndDelete("전체 데이터", db::clearAll);
            case "0" -> {}
            default -> println("  [!] 올바른 번호를 입력해주세요.");
        }
    }

    private void confirmAndDelete(String target, Runnable action) {
        String confirm = prompt(String.format("  [경고] %s를 모두 삭제합니다. 계속할까요? (yes 입력)", target)).trim();
        if ("yes".equalsIgnoreCase(confirm)) {
            action.run();
            println(String.format("  [OK] %s 삭제 완료", target));
        } else {
            println("  취소되었습니다.");
        }
    }

    // ── 4. DB 정보 ────────────────────────────────────────────────────────

    private void printDbInfo() {
        JsonDatabase.DbStats stats = db.getStats();
        println("");
        println(LINE);
        println("  ▶ DB 파일 정보");
        println(LINE);
        println("  경로     : " + db.getDbPath());
        println(String.format("  Users    : %d 건", stats.users()));
        println(String.format("  Products : %d 건", stats.products()));
        println(String.format("  Orders   : %d 건", stats.orders()));
        println(LINE);
    }

    // ── 유틸 ─────────────────────────────────────────────────────────────

    private void printBanner() {
        println("");
        println(DOUBLE_LINE);
        println("  ██████╗ ██╗   ██╗███╗   ███╗███╗   ███╗██╗   ██╗");
        println("  ██╔══██╗██║   ██║████╗ ████║████╗ ████║╚██╗ ██╔╝");
        println("  ██║  ██║██║   ██║██╔████╔██║██╔████╔██║ ╚████╔╝ ");
        println("  ██║  ██║██║   ██║██║╚██╔╝██║██║╚██╔╝██║  ╚██╔╝  ");
        println("  ██████╔╝╚██████╔╝██║ ╚═╝ ██║██║ ╚═╝ ██║   ██║   ");
        println("  ╚═════╝  ╚═════╝ ╚═╝     ╚═╝╚═╝     ╚═╝   ╚═╝   ");
        println("           DATA GENERATOR  v1.0  (JSON DB)");
        println(DOUBLE_LINE);
    }

    private int askCount(String type) {
        String raw = prompt(type + " 생성 개수 입력").trim();
        try {
            int n = Integer.parseInt(raw);
            if (n <= 0) { println("  [!] 1 이상의 숫자를 입력해주세요."); return -1; }
            return n;
        } catch (NumberFormatException e) {
            println("  [!] 숫자를 입력해주세요."); return -1;
        }
    }

    private int askPage() {
        String raw = prompt("페이지 번호 (기본 1, 한 페이지 20개)").trim();
        try {
            int p = raw.isEmpty() ? 1 : Integer.parseInt(raw);
            return Math.max(1, p);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private void paginate(List<String> items, int page) {
        int pageSize = 20;
        int total = items.size();
        int totalPages = (int) Math.ceil((double) total / pageSize);
        int from = (page - 1) * pageSize;
        if (from >= total) {
            println(String.format("  [!] 페이지 범위 초과 (총 %d 페이지)", totalPages));
            return;
        }
        int to = Math.min(from + pageSize, total);
        println(String.format("  [페이지 %d/%d] %d~%d번째 (총 %d건)", page, totalPages, from + 1, to, total));
        println(LINE);
        for (int i = from; i < to; i++) {
            println(items.get(i));
        }
        println(LINE);
    }

    private String prompt(String msg) {
        System.out.print("  > " + msg + " : ");
        return scanner.nextLine();
    }

    private void println(String msg) {
        System.out.println(msg);
    }
}
