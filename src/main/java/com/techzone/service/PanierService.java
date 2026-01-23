package com.techzone.service;

import com.techzone.dto.PanierItemDTO;
import com.techzone.entity.Produit;
import com.techzone.entity.Produit.StatutStock;
import com.techzone.repository.ProduitRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PanierService {
    
    private static final Logger logger = LoggerFactory.getLogger(PanierService.class);
    
    @Autowired
    private ProduitRepository produitRepository;
    
    
    
    private final Map<Long, Map<Long, Integer>> paniers = new HashMap<>();
    
    public String addToPanier(Long userId, Long produitId, Integer quantite) {
        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'id: " + produitId));
        
        
        if (produit.getStatutStock() == StatutStock.EN_RUPTURE) {
            throw new RuntimeException("Le produit est en rupture de stock et ne peut pas être ajouté au panier");
        }
        
        
        paniers.putIfAbsent(userId, new HashMap<>());
        Map<Long, Integer> panier = paniers.get(userId);
        
        
        panier.put(produitId, panier.getOrDefault(produitId, 0) + quantite);
        
        logger.info("Produit {} ajouté au panier de l'utilisateur {}", produitId, userId);
        
        return "Produit ajouté au panier avec succès";
    }
    
    public void removeFromPanier(Long userId, Long produitId) {
        Map<Long, Integer> panier = paniers.get(userId);
        if (panier != null) {
            panier.remove(produitId);
            logger.info("Produit {} retiré du panier de l'utilisateur {}", produitId, userId);
        }
    }
    
    public void updateQuantite(Long userId, Long produitId, Integer quantite) {
        if (quantite <= 0) {
            removeFromPanier(userId, produitId);
            return;
        }
        
        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'id: " + produitId));
        
        
        if (produit.getStatutStock() == StatutStock.EN_RUPTURE) {
            throw new RuntimeException("Le produit est en rupture de stock");
        }
        
        Map<Long, Integer> panier = paniers.get(userId);
        if (panier != null) {
            panier.put(produitId, quantite);
            logger.info("Quantité mise à jour pour le produit {} dans le panier de l'utilisateur {}", produitId, userId);
        }
    }
    
    public List<PanierItemDTO> getPanier(Long userId) {
        Map<Long, Integer> panier = paniers.getOrDefault(userId, new HashMap<>());
        List<PanierItemDTO> items = new ArrayList<>();
        
        for (Map.Entry<Long, Integer> entry : panier.entrySet()) {
            Produit produit = produitRepository.findById(entry.getKey())
                    .orElse(null);
            
            if (produit != null) {
                PanierItemDTO item = new PanierItemDTO();
                item.setProduitId(produit.getId());
                item.setProduitNom(produit.getNom());
                item.setPrixUnitaire(produit.getPrix());
                item.setQuantite(entry.getValue());
                item.setSousTotal(produit.getPrix().multiply(BigDecimal.valueOf(entry.getValue())));
                item.setEnStock(produit.getStatutStock() == StatutStock.EN_STOCK);
                item.setEnPromotion(produit.getEnPromotion());
                items.add(item);
            }
        }
        
        return items;
    }
    
    public void clearPanier(Long userId) {
        paniers.remove(userId);
        logger.info("Panier vidé pour l'utilisateur {}", userId);
    }
    
    public BigDecimal getTotalPanier(Long userId) {
        List<PanierItemDTO> items = getPanier(userId);
        return items.stream()
                .map(PanierItemDTO::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
