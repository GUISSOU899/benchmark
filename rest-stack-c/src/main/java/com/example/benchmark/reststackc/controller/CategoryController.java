package com.example.benchmark.reststackc.controller;

import com.example.benchmark.reststackc.model.Category;
import com.example.benchmark.reststackc.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Chemin de base : /api/categories (aligné avec le T1)
@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService service;

    @Autowired
    public CategoryController(CategoryService service) {
        this.service = service;
    }

    // GET /categories
    @GetMapping
    public List<Category> getAll() {
        return service.getAll();
    }

    // GET /categories/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Category> getById(@PathVariable Long id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // POST /categories (Requis pour MIXED)
    @PostMapping
    public ResponseEntity<Category> create(@Valid @RequestBody Category category) {
        // @Valid déclenche le Bean Validation
        Category savedCategory = service.createOrUpdate(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCategory);
    }

    // PUT /categories/{id} (Requis pour MIXED)
    @PutMapping("/{id}")
    public ResponseEntity<Category> update(@PathVariable Long id, @Valid @RequestBody Category category) {
        return service.getById(id)
                .map(existingCategory -> {
                    // Mettre à jour seulement les champs modifiables
                    existingCategory.setCode(category.getCode());
                    existingCategory.setName(category.getName());
                    // updated_at est mis à jour dans l'entité
                    return ResponseEntity.ok(service.createOrUpdate(existingCategory));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE /categories/{id} (Requis pour MIXED)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.getById(id)
                .map(category -> {
                    service.delete(category);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}