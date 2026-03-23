package com.inventory;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {

    // ID Generation Strategy: SEQUENCE
    // AUTO   -> Hibernate picks strategy based on DB
    // IDENTITY -> DB auto-increment (e.g., MySQL AUTO_INCREMENT)
    // SEQUENCE -> Uses a DB sequence object (e.g., Oracle, PostgreSQL)
    // Here we use IDENTITY since MySQL supports AUTO_INCREMENT
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "price", nullable = false)
    private double price;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    public Product() {}

    public Product(String name, String description, double price, int quantity) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    @Override
    public String toString() {
        return "Product{id=" + id + ", name='" + name + "', description='" + description +
               "', price=" + price + ", quantity=" + quantity + "}";
    }
}
