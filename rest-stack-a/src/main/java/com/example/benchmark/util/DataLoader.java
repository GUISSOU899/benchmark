package com.example.benchmark.util; // Ajustez le package si nécessaire

import com.example.benchmark.service.CategoryService;
import com.example.benchmark.service.ItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DataLoader {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    private final CategoryService categoryService;
    private final ItemService itemService;

    // Le constructeur sera appelé lorsque cette classe sera instanciée
    public DataLoader(CategoryService categoryService, ItemService itemService) {
        this.categoryService = categoryService;
        this.itemService = itemService;
    }

    /**
     * Exécute la vérification du peuplement de la base de données.
     */
    public void runDataCheck() {
        logger.info("Starting Data Check (T1-P) for Stack A...");

        try {
            // Utiliser la méthode de comptage de vos services
            long categoryCount = categoryService.count();

            if (categoryCount >= 2000) {
                long itemCount = itemService.count();

                if (itemCount >= 100000) {
                    logger.info("Database is already fully populated ({} categories, {} items). Skipping data generation.",
                            categoryCount, itemCount);
                } else {
                    logger.warn("Categories exist, but items are incomplete ({}). Please check DB consistency.", itemCount);
                    // Si l'insertion devait se faire ici, elle serait ajoutée. Mais nous la sautons.
                }
            } else {
                logger.warn("Database is empty or incomplete ({} categories found). Please ensure Stack D was run successfully to populate the DB.",
                        categoryCount);
            }
        } catch (Exception e) {
            logger.error("Error during Data Check in Stack A: {}", e.getMessage(), e);
        }

        logger.info("Data Check (T1-P) completed for Stack A.");
    }
}