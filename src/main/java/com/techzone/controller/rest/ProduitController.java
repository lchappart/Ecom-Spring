package com.techzone.controller.rest;

import com.techzone.dto.ApiResponse;
import com.techzone.dto.ProduitDTO;
import com.techzone.dto.ProduitRequest;
import com.techzone.entity.Produit.StatutStock;
import com.techzone.service.ProduitService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProduitController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProduitController.class);
    
    @Autowired
    private ProduitService produitService;
    
    @GetMapping("/produits")
    public ResponseEntity<Page<ProduitDTO>> getAllProduits(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") 
                ? Sort.by(sortBy).descending() 
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<ProduitDTO> produits = produitService.getAllProduits(pageable);
        return ResponseEntity.ok(produits);
    }
    
    @GetMapping("/produits/{id}")
    public ResponseEntity<ProduitDTO> getProduitById(@PathVariable Long id) {
        ProduitDTO produit = produitService.getProduitById(id);
        return ResponseEntity.ok(produit);
    }
    
    @GetMapping("/produits/categorie/{categorieId}")
    public ResponseEntity<Page<ProduitDTO>> getProduitsByCategorie(
            @PathVariable Long categorieId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProduitDTO> produits = produitService.getProduitsByCategorie(categorieId, pageable);
        return ResponseEntity.ok(produits);
    }
    
    @GetMapping("/produits/en-stock")
    public ResponseEntity<Page<ProduitDTO>> getProduitsEnStock(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProduitDTO> produits = produitService.getProduitsEnStock(pageable);
        return ResponseEntity.ok(produits);
    }
    
    @GetMapping("/produits/promotion")
    public ResponseEntity<Page<ProduitDTO>> getProduitsEnPromotion(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProduitDTO> produits = produitService.getProduitsEnPromotion(pageable);
        return ResponseEntity.ok(produits);
    }
    
    @GetMapping("/produits/search")
    public ResponseEntity<Page<ProduitDTO>> searchProduits(
            @RequestParam String nom,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProduitDTO> produits = produitService.searchProduits(nom, pageable);
        return ResponseEntity.ok(produits);
    }
    
    @PostMapping("/admin/produits")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createProduit(@Valid @RequestBody ProduitRequest produitRequest) {
        try {
            ProduitDTO produit = produitService.createProduit(produitRequest);
            logger.info("Produit créé via API: {}", produit.getNom());
            return ResponseEntity.ok(ApiResponse.success("Produit créé avec succès", produit));
        } catch (Exception e) {
            logger.error("Erreur lors de la création du produit: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur lors de la création: " + e.getMessage()));
        }
    }
    
    @PutMapping("/admin/produits/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateProduit(@PathVariable Long id,
                                         @Valid @RequestBody ProduitRequest produitRequest) {
        try {
            ProduitDTO produit = produitService.updateProduit(id, produitRequest);
            logger.info("Produit mis à jour via API: {}", produit.getNom());
            return ResponseEntity.ok(ApiResponse.success("Produit mis à jour avec succès", produit));
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour du produit: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur lors de la mise à jour: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/admin/produits/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteProduit(@PathVariable Long id) {
        try {
            produitService.deleteProduit(id);
            logger.info("Produit supprimé via API: {}", id);
            return ResponseEntity.ok(ApiResponse.success("Produit supprimé avec succès"));
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression du produit: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur lors de la suppression: " + e.getMessage()));
        }
    }
    
    @PutMapping("/admin/produits/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateStatutStock(@PathVariable Long id,
                                               @RequestParam StatutStock statutStock) {
        try {
            ProduitDTO produit = produitService.updateStatutStock(id, statutStock);
            logger.info("Statut de stock mis à jour via API pour le produit: {}", id);
            return ResponseEntity.ok(ApiResponse.success("Statut de stock mis à jour", produit));
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour du statut: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur lors de la mise à jour: " + e.getMessage()));
        }
    }
}
