package com.techzone.dto;

import com.techzone.entity.Commande.StatutCommande;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommandeDTO {
    
    private Long id;
    private LocalDateTime dateCreation;
    private StatutCommande statut;
    private BigDecimal montantTotal;
    private Long utilisateurId;
    private String utilisateurNom;
    private String utilisateurEmail;
    private List<LigneCommandeDTO> lignesCommande;
}
