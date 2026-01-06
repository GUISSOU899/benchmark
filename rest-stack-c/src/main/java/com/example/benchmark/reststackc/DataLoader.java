package com.example.benchmark.reststackc;

import com.example.benchmark.reststackc.repository.CategoryRepository;
import com.example.benchmark.reststackc.repository.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Note: Le code de peuplement massif (insertion des 100k items) est retiré
// ou commenté, car la DB est déjà pleine.

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    // Injection des Repositories JPA de la Stack C
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    public DataLoader(CategoryRepository categoryRepository, ItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("Starting Data Check (T1-P) for Stack C...");

        // On vérifie si les 2000 catégories ont été insérées.
        long categoryCount = categoryRepository.count();

        if (categoryCount >= 2000) {
            long itemCount = itemRepository.count();
            if (itemCount >= 100000) {
                logger.info("Database is already fully populated ({} categories, {} items). Skipping data generation.",
                        categoryCount, itemCount);
            } else {
                // Ce cas ne devrait pas arriver si le peuplement Stack D a réussi,
                // mais c'est une sécurité. Si c'est le cas, vous pourriez avoir
                // besoin du code d'insertion ici.
                logger.warn("Categories exist, but items are incomplete ({}). Please check DB consistency.", itemCount);
            }
        } else {
            logger.warn("Database is empty or incomplete. Please ensure Stack D was run successfully to populate the DB first.");
            // Si la DB est vide, on arrête, car cette Stack ne fait pas le peuplement
            // massif pour ce benchmark.
        }

        logger.info("Data Check (T1-P) completed for Stack C.");
    }
}