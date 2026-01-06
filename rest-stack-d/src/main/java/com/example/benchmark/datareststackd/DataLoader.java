package com.example.benchmark.datareststackd; // Adaptez le package

import com.example.benchmark.datareststackd.model.Category;
import com.example.benchmark.datareststackd.model.Item;
import com.example.benchmark.datareststackd.repository.CategoryRepository;
import com.example.benchmark.datareststackd.repository.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    // Définitions du jeu de données
    private static final int CATEGORY_COUNT = 2000;
    private static final int ITEM_COUNT = 100000; // 100 000
    private static final int ITEMS_PER_CATEGORY = ITEM_COUNT / CATEGORY_COUNT; // 50
    private static final int BATCH_SIZE = 500; // Taille de lot pour l'insertion en masse

    // Simuler un long champ de description de 5 KB
    private static final String HEAVY_DESCRIPTION_BASE = "This is a long, heavy description for performance testing. It simulates additional data load. " +
            "Repeating pattern to ensure the size is sufficient: ";
    private static final int DESCRIPTION_TARGET_SIZE_KB = 5;
    private static final int REPETITIONS = (DESCRIPTION_TARGET_SIZE_KB * 1024) / HEAVY_DESCRIPTION_BASE.length();
    private static final String HEAVY_DESCRIPTION = HEAVY_DESCRIPTION_BASE.repeat(REPETITIONS + 1).substring(0, DESCRIPTION_TARGET_SIZE_KB * 1024);

    public DataLoader(CategoryRepository categoryRepository, ItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting Data Population (T1-P)...");

        if (categoryRepository.count() > 0) {
            log.info("Database is already populated. Skipping data generation.");
            return;
        }

        // 1. Création des Catégories
        List<Category> categories = createCategories();
        categoryRepository.saveAll(categories);
        log.info("Successfully created {} categories.", categories.size());

        // 2. Création et association des Items (en lots)
        createItemsInBatches(categories);
        log.info("Successfully created {} items.", itemRepository.count());

        log.info("Data Population (T1-P) completed successfully.");
    }

    /** Crée et retourne la liste des 2000 catégories. */
    private List<Category> createCategories() {
        List<Category> categories = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 1; i <= CATEGORY_COUNT; i++) {
            Category category = new Category();
            category.setCode(String.format("CAT%04d", i));
            category.setName("Category " + i);
            category.setUpdatedAt(now);
            categories.add(category);
        }
        return categories;
    }

    /** Crée 100 000 items et les associe aux catégories. Utilise des lots pour l'efficacité. */
    private void createItemsInBatches(List<Category> categories) {
        Random random = new Random();
        List<Item> itemsBatch = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        long totalItemsCreated = 0;

        for (int i = 0; i < ITEM_COUNT; i++) {

            // Assigner l'Item à une Catégorie (répartition ~50 items/cat)
            Category category = categories.get(i % CATEGORY_COUNT);

            Item item = new Item();
            item.setSku(String.format("SKU%06d", i + 1));
            item.setName("Item Name " + (i + 1));

            // Simuler le payload lourd (Description de 5 KB)
            item.setDescription(HEAVY_DESCRIPTION);

            // Autres champs pour simuler le payload léger (0.5-1 KB)
            item.setPrice(BigDecimal.valueOf(10.0 + random.nextDouble() * 90.0));
            item.setStock(random.nextInt(1000));

            item.setCategory(category);
            item.setUpdatedAt(now);

            itemsBatch.add(item);
            totalItemsCreated++;

            // Exécution de l'insertion en lot
            if (itemsBatch.size() >= BATCH_SIZE || totalItemsCreated == ITEM_COUNT) {
                itemRepository.saveAll(itemsBatch);
                itemsBatch.clear();
                if (totalItemsCreated % 10000 == 0 || totalItemsCreated == ITEM_COUNT) {
                    log.info("Inserted {} / {} items...", totalItemsCreated, ITEM_COUNT);
                }
            }
        }
    }
}