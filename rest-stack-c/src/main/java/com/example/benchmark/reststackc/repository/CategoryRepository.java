package com.example.benchmark.reststackc.repository;

import com.example.benchmark.reststackc.model.Item;
import com.example.benchmark.reststackc.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    // Spring Data JPA fournit déjà save, findById, findAll, delete.
    // Aucune méthode supplémentaire n'est nécessaire pour l'instant.
}