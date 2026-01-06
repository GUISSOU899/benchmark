package com.example.benchmark.reststackc.service;

import com.example.benchmark.reststackc.model.Item;
import com.example.benchmark.reststackc.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ItemService {

    private final ItemRepository repository;

    @Autowired
    public ItemService(ItemRepository repository) {
        this.repository = repository;
    }

    public Item createOrUpdate(Item item) {
        return repository.save(item);
    }

    public Optional<Item> getById(Long id) {
        return repository.findById(id);
    }

    public void delete(Item item) {
        repository.delete(item);
    }

    // T1 - Scénario READ-heavy / Liste complète (avec pagination)
    public List<Item> getAll(int page, int size) {
        // PageRequest utilise un index de base 0, donc page - 1
        Pageable pageable = PageRequest.of(page - 1, size);
        return repository.findAll(pageable).getContent();
    }

    // T1 - Scénario JOIN-filter (Baseline - Requête 1)
    public List<Item> getByCategoryId(Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        return repository.findByCategory_Id(categoryId, pageable);
    }

    // T1 - Scénario JOIN-filter (Optimisé Anti N+1 - Requête 2)
    public List<Item> getByCategoryIdWithJoinFetch(Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        return repository.findByCategoryIdWithJoinFetch(categoryId, pageable);
    }
}