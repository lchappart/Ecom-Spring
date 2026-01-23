package com.techzone.dto;

import com.techzone.entity.Produit.StatutStock;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProduitRequest {
    
    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 200, message = "Le nom doit contenir entre 2 et 200 caractères")
    private String nom;
    
    @Size(max = 500, message = "La description courte ne doit pas dépasser 500 caractères")
    private String descriptionCourte;
    
    private String description;
    
    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être supérieur à 0")
    private BigDecimal prix;
    
    @NotNull(message = "Le statut de stock est obligatoire")
    private StatutStock statutStock;
    
    private Boolean enPromotion = false;
    
    @NotNull(message = "La catégorie est obligatoire")
    private Long categorieId;
}
