# Skill 3 – HQL: Sorting, Pagination & Aggregates

Extends the Skill 2 Hibernate project with advanced HQL data retrieval.

## Features

| Task | HQL Operation |
|------|--------------|
| Insert 8 products | `session.persist()` |
| Sort by price ASC | `ORDER BY price ASC` |
| Sort by price DESC | `ORDER BY price DESC` |
| Sort by quantity DESC | `ORDER BY quantity DESC` |
| Pagination page 1 | `setFirstResult(0).setMaxResults(3)` |
| Pagination page 2 | `setFirstResult(3).setMaxResults(3)` |
| Count all products | `SELECT COUNT(p) FROM Product p` |
| Count in-stock (qty > 0) | `WHERE p.quantity > 0` |
| Count grouped by description | `GROUP BY p.description` |
| Min & max price | `SELECT MIN(p.price), MAX(p.price)` |
| Group by description | `GROUP BY p.description` |
| Price range filter | `WHERE p.price BETWEEN :min AND :max` |
| LIKE – starts with | `p.name LIKE 'K%'` |
| LIKE – ends with | `p.name LIKE '%e'` |
| LIKE – contains | `p.name LIKE '%a%'` |
| LIKE – exact length | `LENGTH(p.name) = 5` |

## Setup

1. Start MySQL and ensure `retail_inventory` database is accessible.
2. Update credentials in `src/main/resources/hibernate.cfg.xml` if needed.
3. Run `Main.java` – it inserts products and prints all HQL query results.

## Tech Stack
- Java 17, Hibernate 6.4.4, MySQL 8, Maven
