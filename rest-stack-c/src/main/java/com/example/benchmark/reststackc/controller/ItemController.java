package com.example.benchmark.reststackc.controller;

import com.example.benchmark.reststackc.model.Item;
import com.example.benchmark.reststackc.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Chemin de base : /api/items (aligné avec le T1)
@RestController
@RequestMapping("/items")
public class ItemController {

    private final ItemService service;

    @Autowired
    public ItemController(ItemService service) {
        this.service = service;
    }

    // GET /items (READ-heavy list)
    // Utilise les paramètres de requête page et size pour la pagination
    @GetMapping
    public List<Item> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(required = false) Long categoryId, // Pour le scénario JOIN-filter
            @RequestParam(defaultValue = "false") boolean optimized // Pour le test Anti N+1
    ) {
        // T1 - Scénario JOIN-filter : Si categoryId est présent
        if (categoryId != null) {
            if (optimized) {
                // Requête optimisée (JOIN FETCH)
                return service.getByCategoryIdWithJoinFetch(categoryId, page, size);
            } else {
                // Requête de base (peut causer N+1)
                return service.getByCategoryId(categoryId, page, size);
            }
        }

        // T1 - Scénario READ-heavy : Liste simple (pagination)
        return service.getAll(page, size);
    }

    // GET /items/{id} (READ-heavy single item, MIXED)
    @GetMapping("/{id}")
    public ResponseEntity<Item> getById(@PathVariable Long id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // POST /items (MIXED, HEAVY-body)
    @PostMapping
    public ResponseEntity<Item> create(@Valid @RequestBody Item item) {
        Item savedItem = service.createOrUpdate(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedItem);
    }

    // PUT /items/{id} (MIXED, HEAVY-body)
    @PutMapping("/{id}")
    public ResponseEntity<Item> update(@PathVariable Long id, @Valid @RequestBody Item item) {
        return service.getById(id)
                .map(existingItem -> {
                    // Mise à jour des champs requis
                    existingItem.setSku(item.getSku());
                    existingItem.setName(item.getName());
                    existingItem.setPrice(item.getPrice());
                    existingItem.setStock(item.getStock());
                    existingItem.setDescription(item.getDescription());
                    existingItem.setCategory(item.getCategory());

                    return ResponseEntity.ok(service.createOrUpdate(existingItem));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE /items/{id} (MIXED)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.getById(id)
                .map(item -> {
                    service.delete(item);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}