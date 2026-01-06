package com.example.benchmark.service;

import java.util.List;

import com.example.benchmark.model.Category;
import com.example.benchmark.repository.CategoryRepository;

public class CategoryService {
    private final CategoryRepository repository = new CategoryRepository();

    public Category createOrUpdate(Category category) {
        return repository.save(category);
    }

    public void delete(Category category) {
        repository.delete(category);
    }

    public Category getById(Long id) {
        return repository.findById(id);
    }

    public List<Category> getAll(int page, int size) {
        return repository.findAll(page, size);
    }
    // Dans ItemService.java et CategoryService.java
    public long count() {
        return repository.count();
    }
}
