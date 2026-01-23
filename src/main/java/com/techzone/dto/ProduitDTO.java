package com.techzone.dto;

import com.techzone.entity.Produit.StatutStock;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProduitDTO {
    
    private Long id;
    private String nom;
    private String descriptionCourte;
    private String description;
    private BigDecimal prix;
    private StatutStock statutStock;
    private Boolean enPromotion;
    private Long categorieId;
    private String categorieNom;
}
