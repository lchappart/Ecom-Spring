package com.techzone.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Categorie {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(min = 2, max = 100)
    @Column(unique = true, nullable = false, length = 100)
    private String nom;
    
    @Column(length = 500)
    private String description;
    
    @OneToMany(mappedBy = "categorie", cascade = CascadeType.ALL)
    private Set<Produit> produits = new HashSet<>();
}
