package com.inventory;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class ProductDao {

    // CREATE
    public void addProduct(Product product) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(product);
            tx.commit();
            System.out.println("Added: " + product);
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // READ
    public Product getProduct(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Product product = session.get(Product.class, id);
            System.out.println("Retrieved: " + product);
            return product;
        }
    }

    // UPDATE
    public void updateProduct(int id, double newPrice, int newQuantity) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Product product = session.get(Product.class, id);
            if (product != null) {
                product.setPrice(newPrice);
                product.setQuantity(newQuantity);
                session.merge(product);
                tx.commit();
                System.out.println("Updated: " + product);
            } else {
                System.out.println("Product not found with id: " + id);
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // DELETE
    public void deleteProduct(int id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Product product = session.get(Product.class, id);
            if (product != null) {
                session.remove(product);
                tx.commit();
                System.out.println("Deleted product with id: " + id);
            } else {
                System.out.println("Product not found with id: " + id);
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // Task 3a: Sort by price ASC
    public List<Product> getProductsSortedByPriceAsc() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product ORDER BY price ASC", Product.class).list();
        }
    }

    // Task 3b: Sort by price DESC
    public List<Product> getProductsSortedByPriceDesc() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product ORDER BY price DESC", Product.class).list();
        }
    }

    // Task 4: Sort by quantity DESC
    public List<Product> getProductsSortedByQuantityDesc() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product ORDER BY quantity DESC", Product.class).list();
        }
    }

    // Task 5a: Pagination - first 3 products
    public List<Product> getFirstPage() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product", Product.class)
                    .setFirstResult(0).setMaxResults(3).list();
        }
    }

    // Task 5b: Pagination - next 3 products
    public List<Product> getSecondPage() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product", Product.class)
                    .setFirstResult(3).setMaxResults(3).list();
        }
    }

    // Task 6a: Count total products
    public long countAllProducts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT COUNT(p) FROM Product p", Long.class).uniqueResult();
        }
    }

    // Task 6b: Count products where quantity > 0
    public long countInStockProducts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT COUNT(p) FROM Product p WHERE p.quantity > 0", Long.class).uniqueResult();
        }
    }

    // Task 6c: Count products grouped by description
    public void countByDescription() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Object[]> results = session.createQuery(
                    "SELECT p.description, COUNT(p) FROM Product p GROUP BY p.description", Object[].class).list();
            results.forEach(r -> System.out.println("  Description: " + r[0] + " | Count: " + r[1]));
        }
    }

    // Task 6d: Min and max price
    public void getMinMaxPrice() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Object[] result = session.createQuery(
                    "SELECT MIN(p.price), MAX(p.price) FROM Product p", Object[].class).uniqueResult();
            System.out.println("  Min Price: " + result[0] + " | Max Price: " + result[1]);
        }
    }

    // Task 7: GROUP BY description
    public void groupByDescription() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Object[]> results = session.createQuery(
                    "SELECT p.description, COUNT(p), AVG(p.price) FROM Product p GROUP BY p.description", Object[].class).list();
            results.forEach(r -> System.out.println("  Description: " + r[0] + " | Count: " + r[1] + " | Avg Price: " + r[2]));
        }
    }

    // Task 8: WHERE price range filter
    public List<Product> getProductsByPriceRange(double minPrice, double maxPrice) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Product p WHERE p.price BETWEEN :min AND :max", Product.class)
                    .setParameter("min", minPrice)
                    .setParameter("max", maxPrice)
                    .list();
        }
    }

    // Task 9a: Names starting with a pattern
    public List<Product> getProductsNameStartsWith(String prefix) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product p WHERE p.name LIKE :pattern", Product.class)
                    .setParameter("pattern", prefix + "%").list();
        }
    }

    // Task 9b: Names ending with a pattern
    public List<Product> getProductsNameEndsWith(String suffix) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product p WHERE p.name LIKE :pattern", Product.class)
                    .setParameter("pattern", "%" + suffix).list();
        }
    }

    // Task 9c: Names containing a substring
    public List<Product> getProductsNameContains(String substring) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product p WHERE p.name LIKE :pattern", Product.class)
                    .setParameter("pattern", "%" + substring + "%").list();
        }
    }

    // Task 9d: Names with exact character length
    public List<Product> getProductsNameByLength(int length) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product p WHERE LENGTH(p.name) = :len", Product.class)
                    .setParameter("len", length).list();
        }
    }
}
