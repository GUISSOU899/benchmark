package com.example.benchmark.reststackc.service;

import com.example.benchmark.reststackc.model.Category;
import com.example.benchmark.reststackc.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    private final CategoryRepository repository;

    @Autowired
    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public Category createOrUpdate(Category category) {
        return repository.save(category);
    }

    public Optional<Category> getById(Long id) {
        return repository.findById(id);
    }

    public List<Category> getAll() {
        return repository.findAll();
    }

    public void delete(Category category) {
        repository.delete(category);
    }
}