package com.example.benchmark.repository;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import com.example.benchmark.model.Category;
import com.example.benchmark.util.HibernateUtil;

public class CategoryRepository {

    public Category save(Category category) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.saveOrUpdate(category);
            tx.commit();
            return category;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    public void delete(Category category) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.delete(category);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    public Category findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Category.class, id);
        }
    }

    public List<Category> findAll(int page, int size) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Category", Category.class)
                    .setFirstResult((page - 1) * size)
                    .setMaxResults(size)
                    .list();
        }
    }

    /**
     * AJOUT ESSENTIEL : Compte le nombre total de catégories (pour le DataLoader).
     */
    public long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery("select count(c) from Category c", Long.class)
                    .uniqueResult();
            // Retourne le compte ou 0 si null (devrait rarement être null)
            return count != null ? count : 0;
        }
    }
}