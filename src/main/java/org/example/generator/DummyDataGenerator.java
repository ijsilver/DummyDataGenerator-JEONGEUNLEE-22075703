package org.example.generator;

import org.example.model.Order;
import org.example.model.Product;
import org.example.model.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DummyDataGenerator {

    private static final Random RNG = new Random();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ── 한국 이름 풀 ───────────────────────────────────────────────────────

    private static final String[] LAST_NAMES = {
            "김", "이", "박", "최", "정", "강", "조", "윤", "장", "임",
            "한", "오", "서", "신", "권", "황", "안", "송", "류", "전"
    };
    private static final String[] FIRST_NAMES = {
            "민준", "서준", "도윤", "예준", "시우", "하준", "지호", "준서", "준우", "현우",
            "서연", "서윤", "지우", "서현", "하은", "하윤", "민서", "지유", "윤서", "채원",
            "수빈", "지원", "유진", "민지", "지현", "수현", "은지", "혜린", "나은", "예린"
    };

    // ── 주소 풀 ────────────────────────────────────────────────────────────

    private static final String[] CITIES = {
            "서울시 강남구", "서울시 마포구", "서울시 송파구", "서울시 종로구", "서울시 용산구",
            "부산시 해운대구", "부산시 중구", "인천시 남동구", "대구시 수성구", "광주시 서구",
            "대전시 유성구", "울산시 남구", "경기 성남시", "경기 수원시", "경기 고양시"
    };
    private static final String[] STREETS = {
            "테헤란로", "강남대로", "홍익로", "한강대로", "세종대로",
            "중앙로", "시청로", "대학로", "번화가로", "행복로"
    };

    // ── 상품 풀 ────────────────────────────────────────────────────────────

    private static final String[][] PRODUCTS = {
            {"전자제품", "스마트폰 Pro", "노트북 Air", "무선 이어폰", "스마트워치", "태블릿 PC"},
            {"의류",    "캐주얼 티셔츠", "청바지", "후드 집업", "운동복 세트", "코트"},
            {"식품",    "유기농 쌀 5kg", "제주 감귤 선물세트", "참기름 세트", "한우 선물세트", "녹차 세트"},
            {"가구",    "원목 책상", "소파 3인용", "침대 프레임", "책장 5단", "식탁 세트"},
            {"스포츠",  "러닝화", "요가 매트", "덤벨 세트", "자전거 헬멧", "테니스 라켓"},
            {"도서",    "클린 코드", "자바 프로그래밍", "데이터베이스 완전정복", "알고리즘 입문", "디자인 패턴"}
    };

    private static final String[] ORDER_STATUSES = {
            "주문완료", "결제완료", "배송준비중", "배송중", "배송완료", "취소"
    };
    private static final int[] STATUS_WEIGHTS = {5, 20, 15, 25, 30, 5};

    // ── User 생성 ──────────────────────────────────────────────────────────

    public List<User> generateUsers(int count) {
        List<User> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String name = LAST_NAMES[RNG.nextInt(LAST_NAMES.length)]
                    + FIRST_NAMES[RNG.nextInt(FIRST_NAMES.length)];
            String email = toRomanized(name) + RNG.nextInt(1000) + "@example.com";
            String phone = String.format("010-%04d-%04d", RNG.nextInt(10000), RNG.nextInt(10000));
            int age = 18 + RNG.nextInt(47);
            String address = CITIES[RNG.nextInt(CITIES.length)]
                    + " " + STREETS[RNG.nextInt(STREETS.length)]
                    + " " + (RNG.nextInt(200) + 1) + "번길 " + (RNG.nextInt(50) + 1);
            String createdAt = randomPastDateTime();

            list.add(new User(uuid(), name, email, phone, age, address, createdAt));
        }
        return list;
    }

    // ── Product 생성 ───────────────────────────────────────────────────────

    public List<Product> generateProducts(int count) {
        List<Product> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String[] group = PRODUCTS[RNG.nextInt(PRODUCTS.length)];
            String category = group[0];
            String name = group[1 + RNG.nextInt(group.length - 1)];
            int price = (RNG.nextInt(200) + 1) * 1000;
            int stock = RNG.nextInt(500) + 1;
            String description = category + " 카테고리의 인기 상품입니다.";
            String createdAt = randomPastDateTime();

            list.add(new Product(uuid(), name, category, price, stock, description, createdAt));
        }
        return list;
    }

    // ── Order 생성 (User/Product 목록 필요) ────────────────────────────────

    public List<Order> generateOrders(int count, List<User> users, List<Product> products) {
        if (users.isEmpty() || products.isEmpty()) {
            throw new IllegalStateException("주문 생성을 위해 User 와 Product 가 최소 1개 이상 필요합니다.");
        }
        List<Order> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            User user = users.get(RNG.nextInt(users.size()));
            Product product = products.get(RNG.nextInt(products.size()));
            int qty = RNG.nextInt(5) + 1;
            String status = weightedPick(ORDER_STATUSES, STATUS_WEIGHTS);
            String createdAt = randomPastDateTime();

            list.add(new Order(
                    uuid(),
                    user.getId(), product.getId(),
                    product.getName(), user.getName(),
                    qty, product.getPrice() * qty,
                    status, createdAt
            ));
        }
        return list;
    }

    // ── 헬퍼 ───────────────────────────────────────────────────────────────

    private String uuid() {
        return UUID.randomUUID().toString();
    }

    private String randomPastDateTime() {
        LocalDateTime now = LocalDateTime.now();
        long daysBack = RNG.nextInt(365);
        long hoursBack = RNG.nextInt(24);
        return now.minusDays(daysBack).minusHours(hoursBack).format(FMT);
    }

    private String toRomanized(String korName) {
        // 간단한 로마자 근사 (이메일용)
        Map<String, String> map = new LinkedHashMap<>();
        map.put("김", "kim"); map.put("이", "lee"); map.put("박", "park");
        map.put("최", "choi"); map.put("정", "jung"); map.put("강", "kang");
        map.put("조", "cho"); map.put("윤", "yoon"); map.put("장", "jang");
        map.put("임", "lim"); map.put("한", "han"); map.put("오", "oh");
        map.put("서", "seo"); map.put("신", "shin"); map.put("권", "kwon");
        map.put("황", "hwang"); map.put("안", "ahn"); map.put("송", "song");
        map.put("류", "ryu"); map.put("전", "jeon");

        String result = korName;
        for (Map.Entry<String, String> e : map.entrySet()) {
            result = result.replace(e.getKey(), e.getValue());
        }
        return result.replaceAll("[^a-z0-9]", "user");
    }

    private String weightedPick(String[] items, int[] weights) {
        int total = Arrays.stream(weights).sum();
        int r = RNG.nextInt(total);
        int cumulative = 0;
        for (int i = 0; i < items.length; i++) {
            cumulative += weights[i];
            if (r < cumulative) return items[i];
        }
        return items[items.length - 1];
    }
}
