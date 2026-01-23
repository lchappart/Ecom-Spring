package com.techzone.service;

import com.techzone.dto.CommandeDTO;
import com.techzone.dto.LigneCommandeDTO;
import com.techzone.dto.PanierItemDTO;
import com.techzone.entity.Commande;
import com.techzone.entity.Commande.StatutCommande;
import com.techzone.entity.LigneCommande;
import com.techzone.entity.Produit;
import com.techzone.entity.Utilisateur;
import com.techzone.repository.CommandeRepository;
import com.techzone.repository.ProduitRepository;
import com.techzone.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommandeService {
    
    private static final Logger logger = LoggerFactory.getLogger(CommandeService.class);
    
    @Autowired
    private CommandeRepository commandeRepository;
    
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    
    @Autowired
    private ProduitRepository produitRepository;
    
    @Autowired
    private PanierService panierService;
    
    @Transactional
    public CommandeDTO createCommande(Long userId) {
        Utilisateur utilisateur = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'id: " + userId));
        
        List<PanierItemDTO> panierItems = panierService.getPanier(userId);
        
        if (panierItems.isEmpty()) {
            throw new RuntimeException("Le panier est vide");
        }
        
        
        for (PanierItemDTO item : panierItems) {
            if (!item.getEnStock()) {
                throw new RuntimeException("Le produit " + item.getProduitNom() + " est en rupture de stock");
            }
        }
        
        
        Commande commande = new Commande();
        commande.setUtilisateur(utilisateur);
        commande.setStatut(StatutCommande.EN_ATTENTE);
        commande.setMontantTotal(BigDecimal.ZERO);
        
        BigDecimal montantTotal = BigDecimal.ZERO;
        
        
        for (PanierItemDTO item : panierItems) {
            Produit produit = produitRepository.findById(item.getProduitId())
                    .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'id: " + item.getProduitId()));
            
            LigneCommande ligneCommande = new LigneCommande();
            ligneCommande.setCommande(commande);
            ligneCommande.setProduit(produit);
            ligneCommande.setQuantite(item.getQuantite());
            ligneCommande.setPrixUnitaire(item.getPrixUnitaire());
            ligneCommande.setSousTotal(item.getSousTotal());
            
            commande.getLignesCommande().add(ligneCommande);
            montantTotal = montantTotal.add(item.getSousTotal());
        }
        
        commande.setMontantTotal(montantTotal);
        
        Commande savedCommande = commandeRepository.save(commande);
        
        
        panierService.clearPanier(userId);
        
        logger.info("Commande créée pour l'utilisateur {}: {}", userId, savedCommande.getId());
        
        return convertToDTO(savedCommande);
    }
    
    public Page<CommandeDTO> getCommandesByUser(Long userId, Pageable pageable) {
        Page<Commande> commandes = commandeRepository.findByUtilisateurId(userId, pageable);
        return commandes.map(this::convertToDTO);
    }
    
    public Page<CommandeDTO> getAllCommandes(Pageable pageable) {
        Page<Commande> commandes = commandeRepository.findAll(pageable);
        return commandes.map(this::convertToDTO);
    }
    
    public CommandeDTO getCommandeById(Long commandeId) {
        Commande commande = commandeRepository.findById(commandeId)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée avec l'id: " + commandeId));
        return convertToDTO(commande);
    }
    
    @Transactional
    public CommandeDTO updateStatutCommande(Long commandeId, StatutCommande statut) {
        Commande commande = commandeRepository.findById(commandeId)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée avec l'id: " + commandeId));
        
        commande.setStatut(statut);
        Commande updatedCommande = commandeRepository.save(commande);
        
        logger.info("Statut de la commande {} mis à jour: {}", commandeId, statut);
        
        return convertToDTO(updatedCommande);
    }
    
    private CommandeDTO convertToDTO(Commande commande) {
        CommandeDTO dto = new CommandeDTO();
        dto.setId(commande.getId());
        dto.setDateCreation(commande.getDateCreation());
        dto.setStatut(commande.getStatut());
        dto.setMontantTotal(commande.getMontantTotal());
        dto.setUtilisateurId(commande.getUtilisateur().getId());
        dto.setUtilisateurNom(commande.getUtilisateur().getNom() + " " + commande.getUtilisateur().getPrenom());
        dto.setUtilisateurEmail(commande.getUtilisateur().getEmail());
        
        List<LigneCommandeDTO> lignesDTO = commande.getLignesCommande().stream()
                .map(this::convertLigneToDTO)
                .collect(Collectors.toList());
        dto.setLignesCommande(lignesDTO);
        
        return dto;
    }
    
    private LigneCommandeDTO convertLigneToDTO(LigneCommande ligneCommande) {
        LigneCommandeDTO dto = new LigneCommandeDTO();
        dto.setId(ligneCommande.getId());
        dto.setProduitId(ligneCommande.getProduit().getId());
        dto.setProduitNom(ligneCommande.getProduit().getNom());
        dto.setQuantite(ligneCommande.getQuantite());
        dto.setPrixUnitaire(ligneCommande.getPrixUnitaire());
        dto.setSousTotal(ligneCommande.getSousTotal());
        return dto;
    }
}
