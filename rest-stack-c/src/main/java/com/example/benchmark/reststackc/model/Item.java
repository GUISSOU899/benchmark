package com.example.benchmark.reststackc.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "item")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Validation : Le SKU ne doit pas être vide.
    @NotBlank(message = "Le SKU est obligatoire.")
    @Size(max = 64, message = "Le SKU ne doit pas dépasser 64 caractères.")
    @Column(unique = true, nullable = false, length = 64)
    private String sku;

    // Validation : Le nom ne doit pas être vide.
    @NotBlank(message = "Le nom de l'item est obligatoire.")
    @Size(max = 128, message = "Le nom ne doit pas dépasser 128 caractères.")
    @Column(nullable = false, length = 128)
    private String name;

    // Validation : Le prix doit être présent et être supérieur ou égal à zéro.
    @NotNull(message = "Le prix est obligatoire.")
    @DecimalMin(value = "0.00", inclusive = true, message = "Le prix ne peut pas être négatif.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    // Validation : Le stock doit être présent et être non négatif.
    @NotNull(message = "Le stock est obligatoire.")
    @Min(value = 0, message = "Le stock ne peut pas être négatif.")
    @Column(nullable = false)
    private Integer stock;

    // ***************************************************************
    // CORRECTION ESSENTIELLE : Passage à TEXT et augmentation de la taille
    // La taille maximale est passée à 6000 pour couvrir les 5120 octets.
    @Size(max = 6000, message = "La description est trop longue (max 6000 octets pour 5KB).")
    @Column(
            nullable = true,
            columnDefinition = "TEXT" // Indique à PostgreSQL d'utiliser le type TEXT
    )
    private String description;
    // ***************************************************************

    // Validation : La catégorie doit être fournie.
    @NotNull(message = "La catégorie est obligatoire.")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    // ===================================
    // Getters / Setters / Constructors
    // (Les Getters et Setters restent les mêmes que dans votre version)
    // ===================================

    public Item() {}

    // Ajoutez un constructeur si nécessaire pour les tests ou le DataLoader

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}