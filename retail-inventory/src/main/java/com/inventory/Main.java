package com.inventory;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        ProductDao dao = new ProductDao();

        // Task 2: Insert 8 products
        System.out.println("=== INSERT PRODUCTS ===");
        dao.addProduct(new Product("Laptop",     "Electronics", 75000.00, 10));
        dao.addProduct(new Product("Mouse",      "Electronics",   999.00, 50));
        dao.addProduct(new Product("Keyboard",   "Electronics",  3500.00, 30));
        dao.addProduct(new Product("Monitor",    "Electronics", 18000.00,  8));
        dao.addProduct(new Product("Headphones", "Electronics",  4500.00, 20));
        dao.addProduct(new Product("USB Hub",    "Accessories",  1200.00, 40));
        dao.addProduct(new Product("Webcam",     "Electronics",  3200.00, 15));
        dao.addProduct(new Product("Desk Lamp",  "Accessories",   850.00,  0));

        // Task 3a: Sort by price ASC
        System.out.println("\n=== SORT BY PRICE ASC ===");
        dao.getProductsSortedByPriceAsc().forEach(System.out::println);

        // Task 3b: Sort by price DESC
        System.out.println("\n=== SORT BY PRICE DESC ===");
        dao.getProductsSortedByPriceDesc().forEach(System.out::println);

        // Task 4: Sort by quantity DESC
        System.out.println("\n=== SORT BY QUANTITY DESC ===");
        dao.getProductsSortedByQuantityDesc().forEach(System.out::println);

        // Task 5a: First 3 products (page 1)
        System.out.println("\n=== PAGINATION: FIRST 3 ===");
        dao.getFirstPage().forEach(System.out::println);

        // Task 5b: Next 3 products (page 2)
        System.out.println("\n=== PAGINATION: NEXT 3 ===");
        dao.getSecondPage().forEach(System.out::println);

        // Task 6a: Count all products
        System.out.println("\n=== COUNT ALL PRODUCTS ===");
        System.out.println("  Total: " + dao.countAllProducts());

        // Task 6b: Count products with quantity > 0
        System.out.println("\n=== COUNT IN-STOCK PRODUCTS (quantity > 0) ===");
        System.out.println("  In Stock: " + dao.countInStockProducts());

        // Task 6c: Count grouped by description
        System.out.println("\n=== COUNT BY DESCRIPTION ===");
        for (Object[] row : dao.countByDescription()) {
            System.out.println("  Description: " + row[0] + " | Count: " + row[1]);
        }

        // Task 6d: Min and max price
        System.out.println("\n=== MIN & MAX PRICE ===");
        Object[] minMax = dao.getMinMaxPrice();
        System.out.println("  Min Price: " + minMax[0] + " | Max Price: " + minMax[1]);

        // Task 7: GROUP BY description
        System.out.println("\n=== GROUP BY DESCRIPTION ===");
        for (Object[] row : dao.groupByDescription()) {
            System.out.println("  Description: " + row[0] + " | Count: " + row[1] + " | Avg Price: " + row[2]);
        }

        // Task 8: WHERE price range
        System.out.println("\n=== PRODUCTS PRICED BETWEEN 1000 AND 5000 ===");
        dao.getProductsByPriceRange(1000, 5000).forEach(System.out::println);

        // Task 9a: Names starting with 'K'
        System.out.println("\n=== NAMES STARTING WITH 'K' ===");
        dao.getProductsNameStartsWith("K").forEach(System.out::println);

        // Task 9b: Names ending with 'e'
        System.out.println("\n=== NAMES ENDING WITH 'e' ===");
        dao.getProductsNameEndsWith("e").forEach(System.out::println);

        // Task 9c: Names containing 'a'
        System.out.println("\n=== NAMES CONTAINING 'a' ===");
        dao.getProductsNameContains("a").forEach(System.out::println);

        // Task 9d: Names with exactly 5 characters
        System.out.println("\n=== NAMES WITH EXACTLY 5 CHARACTERS ===");
        dao.getProductsNameByLength(5).forEach(System.out::println);

        HibernateUtil.shutdown();
    }
}
