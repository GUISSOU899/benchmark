package com.example.benchmark.repository;

import java.util.List;

import com.example.benchmark.dto.ItemDTO;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.example.benchmark.model.Item;
import com.example.benchmark.util.HibernateUtil;

public class ItemRepository {

    public Item save(Item item) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.saveOrUpdate(item);
            tx.commit();
            return item;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    public void delete(Item item) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.delete(item);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    public Item findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Item.class, id);
        }
    }

    public List<Item> findAll(int page, int size) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Item", Item.class)
                    .setFirstResult((page - 1) * size)
                    .setMaxResults(size)
                    .list();
        }
    }

    public List<Item> findByCategoryId(Long categoryId, int page, int size) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Item> query = session.createQuery("from Item i where i.category.id = :cid", Item.class);
            query.setParameter("cid", categoryId);
            query.setFirstResult((page - 1) * size);
            query.setMaxResults(size);
            return query.list();
        }
    }

    // Anti-N+1 example
    public List<Item> findByCategoryIdWithJoinFetch(Long categoryId, int page, int size) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Item> query = session.createQuery(
                    "select i from Item i join fetch i.category c where c.id = :cid", Item.class);
            query.setParameter("cid", categoryId);
            query.setFirstResult((page - 1) * size);
            query.setMaxResults(size);
            return query.list();
        }
    }

    public List<ItemDTO> findAllDto(int page, int size) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select new com.example.benchmark.dto.ItemDTO(" +
                                    "  i.id, i.sku, i.name, i.price, i.stock, c.id, c.code, c.name" +
                                    ") from Item i join i.category c order by i.id",
                            ItemDTO.class)
                    .setFirstResult((page - 1) * size)
                    .setMaxResults(size)
                    .list();
        }
    }


    /**
     * AJOUT ESSENTIEL : Compte le nombre total d'items (pour le DataLoader).
     */
    public long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery("select count(i) from Item i", Long.class)
                    .uniqueResult();
            return count != null ? count : 0;
        }
    }
}