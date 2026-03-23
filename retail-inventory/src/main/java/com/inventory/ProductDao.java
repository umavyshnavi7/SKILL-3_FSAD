package com.inventory;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class ProductDao {

    // CREATE
    public void addProduct(Product product) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(product);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Failed to add product", e);
        }
    }

    // READ by id
    public Product getProduct(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Product.class, id);
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to get product with id: " + id, e);
        }
    }

    // READ all
    public List<Product> getAllProducts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product", Product.class).list();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to get all products", e);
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
            }
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Failed to update product with id: " + id, e);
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
            }
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Failed to delete product with id: " + id, e);
        }
    }

    // Task 3a: Sort by price ASC
    public List<Product> getProductsSortedByPriceAsc() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product ORDER BY price ASC", Product.class).list();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to sort products by price ASC", e);
        }
    }

    // Task 3b: Sort by price DESC
    public List<Product> getProductsSortedByPriceDesc() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product ORDER BY price DESC", Product.class).list();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to sort products by price DESC", e);
        }
    }

    // Task 4: Sort by quantity DESC
    public List<Product> getProductsSortedByQuantityDesc() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product ORDER BY quantity DESC", Product.class).list();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to sort products by quantity", e);
        }
    }

    // Task 5a: Pagination - first 3 products
    public List<Product> getFirstPage() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product", Product.class)
                    .setFirstResult(0).setMaxResults(3).list();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to get first page", e);
        }
    }

    // Task 5b: Pagination - next 3 products
    public List<Product> getSecondPage() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product", Product.class)
                    .setFirstResult(3).setMaxResults(3).list();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to get second page", e);
        }
    }

    // Task 6a: Count total products
    public long countAllProducts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT COUNT(p) FROM Product p", Long.class).uniqueResult();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to count products", e);
        }
    }

    // Task 6b: Count products where quantity > 0
    public long countInStockProducts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT COUNT(p) FROM Product p WHERE p.quantity > 0", Long.class).uniqueResult();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to count in-stock products", e);
        }
    }

    // Task 6c: Count grouped by description
    public List<Object[]> countByDescription() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT p.description, COUNT(p) FROM Product p GROUP BY p.description",
                    Object[].class).list();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to count by description", e);
        }
    }

    // Task 6d: Min and max price
    public Object[] getMinMaxPrice() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT MIN(p.price), MAX(p.price) FROM Product p",
                    Object[].class).uniqueResult();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to get min/max price", e);
        }
    }

    // Task 7: GROUP BY description with avg price
    public List<Object[]> groupByDescription() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT p.description, COUNT(p), AVG(p.price) FROM Product p GROUP BY p.description",
                    Object[].class).list();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to group by description", e);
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
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to filter by price range", e);
        }
    }

    // Task 9a: Names starting with a pattern
    public List<Product> getProductsNameStartsWith(String prefix) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product p WHERE p.name LIKE :pattern", Product.class)
                    .setParameter("pattern", prefix + "%").list();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to search by name prefix", e);
        }
    }

    // Task 9b: Names ending with a pattern
    public List<Product> getProductsNameEndsWith(String suffix) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product p WHERE p.name LIKE :pattern", Product.class)
                    .setParameter("pattern", "%" + suffix).list();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to search by name suffix", e);
        }
    }

    // Task 9c: Names containing a substring
    public List<Product> getProductsNameContains(String substring) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product p WHERE p.name LIKE :pattern", Product.class)
                    .setParameter("pattern", "%" + substring + "%").list();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to search by name substring", e);
        }
    }

    // Task 9d: Names with exact character length
    public List<Product> getProductsNameByLength(int length) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product p WHERE LENGTH(p.name) = :len", Product.class)
                    .setParameter("len", length).list();
        } catch (HibernateException e) {
            throw new RuntimeException("Failed to search by name length", e);
        }
    }
}
