package com.example.benchmark.datareststackd.repository;

import com.example.benchmark.datareststackd.model.Item;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import java.util.List;

@RepositoryRestResource(collectionResourceRel = "items", path = "items")
public interface ItemRepository extends JpaRepository<Item, Long> {

    // Expose le Query Method pour le Scénario JOIN-filter T1
    // Accessible via /api/items/search/findByCategoryId?categoryId=X
    List<Item> findByCategory_Id(Long categoryId, Pageable pageable);
}