package com.example.benchmark.reststackc.repository;

import com.example.benchmark.reststackc.model.Item;
import com.example.benchmark.reststackc.model.Category;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    // CORRIGÉ : Utilise 'Category_Id' pour traverser la relation 'category' et accéder à son ID.
    // Requête 1 : Filtrage simple par CategoryId (Baseline)
    List<Item> findByCategory_Id(Long categoryId, Pageable pageable);

    // Requête 2 : Filtrage optimisé par CategoryId (Anti N+1)
    // Cette requête était déjà correcte car elle utilise JPQL explicite.
    @Query("SELECT i FROM Item i JOIN FETCH i.category c WHERE c.id = :categoryId")
    List<Item> findByCategoryIdWithJoinFetch(@Param("categoryId") Long categoryId, Pageable pageable);
}