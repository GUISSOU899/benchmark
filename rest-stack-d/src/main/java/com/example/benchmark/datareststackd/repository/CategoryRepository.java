package com.example.benchmark.datareststackd.repository;

import com.example.benchmark.datareststackd.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(collectionResourceRel = "categories", path = "categories")
public interface CategoryRepository extends JpaRepository<Category, Long> {
    // CRUD exposé automatiquement ici
}