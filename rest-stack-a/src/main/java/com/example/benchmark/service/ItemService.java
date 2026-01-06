package com.example.benchmark.service;

import java.util.List;

import com.example.benchmark.dto.ItemDTO;
import com.example.benchmark.model.Item;
import com.example.benchmark.repository.ItemRepository;

public class ItemService {
    private final ItemRepository repository = new ItemRepository();
    private static final boolean BENCH_JOINFETCH =
            Boolean.parseBoolean(System.getenv().getOrDefault("BENCH_JOINFETCH", "false"));

    public Item createOrUpdate(Item item) {
        return repository.save(item);
    }

    public void delete(Item item) {
        repository.delete(item);
    }

    public Item getById(Long id) {
        return repository.findById(id);
    }

    public List<Item> getAll(int page, int size) {
        return repository.findAll(page, size);
    }
    // Dans ItemService.java et CategoryService.java
    public long count() {
        return repository.count();
    }

    public List<Item> getByCategoryId(Long categoryId, int page, int size) {
        if (BENCH_JOINFETCH) {
            return repository.findByCategoryIdWithJoinFetch(categoryId, page, size);
        }
        return repository.findByCategoryId(categoryId, page, size);
    }

    public List<Item> getByCategoryIdWithJoinFetch(Long categoryId, int page, int size) {
        return repository.findByCategoryIdWithJoinFetch(categoryId, page, size);
    }

    public List<ItemDTO> getAllDto(int page, int size) {
        return repository.findAllDto(page, size);
    }

}
