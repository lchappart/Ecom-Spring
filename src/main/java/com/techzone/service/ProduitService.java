package com.techzone.service;

import com.techzone.dto.ProduitDTO;
import com.techzone.dto.ProduitRequest;
import com.techzone.entity.Categorie;
import com.techzone.entity.Produit;
import com.techzone.entity.Produit.StatutStock;
import com.techzone.repository.CategorieRepository;
import com.techzone.repository.ProduitRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class ProduitService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProduitService.class);
    
    @Autowired
    private ProduitRepository produitRepository;
    
    @Autowired
    private CategorieRepository categorieRepository;
    
    public Page<ProduitDTO> getAllProduits(Pageable pageable) {
        Page<Produit> produits = produitRepository.findAll(pageable);
        return produits.map(this::convertToDTO);
    }
    
    public ProduitDTO getProduitById(Long id) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'id: " + id));
        return convertToDTO(produit);
    }
    
    public Page<ProduitDTO> getProduitsByCategorie(Long categorieId, Pageable pageable) {
        Page<Produit> produits = produitRepository.findByCategorieId(categorieId, pageable);
        return produits.map(this::convertToDTO);
    }
    
    public Page<ProduitDTO> getProduitsEnStock(Pageable pageable) {
        Page<Produit> produits = produitRepository.findByStatutStock(StatutStock.EN_STOCK, pageable);
        return produits.map(this::convertToDTO);
    }
    
    public Page<ProduitDTO> getProduitsEnPromotion(Pageable pageable) {
        Page<Produit> produits = produitRepository.findByEnPromotion(true, pageable);
        return produits.map(this::convertToDTO);
    }
    
    public Page<ProduitDTO> searchProduits(String nom, Pageable pageable) {
        Page<Produit> produits = produitRepository.searchByNom(nom, pageable);
        return produits.map(this::convertToDTO);
    }
    
    @Transactional
    public ProduitDTO createProduit(ProduitRequest produitRequest) {
        Categorie categorie = categorieRepository.findById(produitRequest.getCategorieId())
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée avec l'id: " + produitRequest.getCategorieId()));
        
        Produit produit = new Produit();
        produit.setNom(produitRequest.getNom());
        produit.setDescriptionCourte(produitRequest.getDescriptionCourte());
        produit.setDescription(produitRequest.getDescription());
        produit.setPrix(produitRequest.getPrix());
        produit.setStatutStock(produitRequest.getStatutStock());
        produit.setEnPromotion(produitRequest.getEnPromotion() != null ? produitRequest.getEnPromotion() : false);
        produit.setCategorie(categorie);
        
        Produit savedProduit = produitRepository.save(produit);
        logger.info("Produit créé: {}", savedProduit.getNom());
        
        return convertToDTO(savedProduit);
    }
    
    @Transactional
    public ProduitDTO updateProduit(Long id, ProduitRequest produitRequest) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'id: " + id));
        
        Categorie categorie = categorieRepository.findById(produitRequest.getCategorieId())
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée avec l'id: " + produitRequest.getCategorieId()));
        
        produit.setNom(produitRequest.getNom());
        produit.setDescriptionCourte(produitRequest.getDescriptionCourte());
        produit.setDescription(produitRequest.getDescription());
        produit.setPrix(produitRequest.getPrix());
        produit.setStatutStock(produitRequest.getStatutStock());
        produit.setEnPromotion(produitRequest.getEnPromotion() != null ? produitRequest.getEnPromotion() : false);
        produit.setCategorie(categorie);
        
        Produit updatedProduit = produitRepository.save(produit);
        logger.info("Produit mis à jour: {}", updatedProduit.getNom());
        
        return convertToDTO(updatedProduit);
    }
    
    @Transactional
    public void deleteProduit(Long id) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'id: " + id));
        
        produitRepository.delete(produit);
        logger.info("Produit supprimé: {}", produit.getNom());
    }
    
    @Transactional
    public ProduitDTO updateStatutStock(Long id, StatutStock statutStock) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'id: " + id));
        
        produit.setStatutStock(statutStock);
        Produit updatedProduit = produitRepository.save(produit);
        logger.info("Statut de stock mis à jour pour le produit {}: {}", updatedProduit.getNom(), statutStock);
        
        return convertToDTO(updatedProduit);
    }
    
    private ProduitDTO convertToDTO(Produit produit) {
        ProduitDTO dto = new ProduitDTO();
        dto.setId(produit.getId());
        dto.setNom(produit.getNom());
        dto.setDescriptionCourte(produit.getDescriptionCourte());
        dto.setDescription(produit.getDescription());
        dto.setPrix(produit.getPrix());
        dto.setStatutStock(produit.getStatutStock());
        dto.setEnPromotion(produit.getEnPromotion());
        dto.setCategorieId(produit.getCategorie().getId());
        dto.setCategorieNom(produit.getCategorie().getNom());
        return dto;
    }
}
