package com.example.benchmark.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;


@Entity
@Table(name = "category")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Validation : Le code ne doit pas être vide et sa taille max est 32.
    @NotBlank(message = "Le code de la catégorie est obligatoire.")
    @Size(max = 32, message = "Le code ne doit pas dépasser 32 caractères.")
    @Column(unique = true, nullable = false, length = 32)
    private String code;

    // Validation : Le nom ne doit pas être vide.
    @NotBlank(message = "Le nom de la catégorie est obligatoire.")
    @Size(max = 128, message = "Le nom ne doit pas dépasser 128 caractères.")
    @Column(nullable = false, length = 128)
    private String name;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Item> items = new ArrayList<>();
    @PrePersist
    public void prePersist() { this.updatedAt = java.time.LocalDateTime.now(); }

    @PreUpdate
    public void preUpdate() { this.updatedAt = java.time.LocalDateTime.now(); }


    // Getters / Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }
}
