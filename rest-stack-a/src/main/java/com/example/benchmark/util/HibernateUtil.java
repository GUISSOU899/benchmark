package com.example.benchmark.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import com.example.benchmark.model.Category;
import com.example.benchmark.model.Item;

public class HibernateUtil {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration();

            // Cherche hibernate.cfg.xml par défaut dans le classpath
            configuration.configure();

            configuration.addAnnotatedClass(Category.class);
            configuration.addAnnotatedClass(Item.class);
            return configuration.buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("Initial SessionFactory creation failed." + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        getSessionFactory().close();
    }
}