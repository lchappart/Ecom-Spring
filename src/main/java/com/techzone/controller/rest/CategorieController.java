package com.techzone.controller.rest;

import com.techzone.dto.ApiResponse;
import com.techzone.dto.CategorieDTO;
import com.techzone.dto.CategorieRequest;
import com.techzone.service.CategorieService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CategorieController {
    
    private static final Logger logger = LoggerFactory.getLogger(CategorieController.class);
    
    @Autowired
    private CategorieService categorieService;
    
    @GetMapping("/categories")
    public ResponseEntity<List<CategorieDTO>> getAllCategories() {
        List<CategorieDTO> categories = categorieService.getAllCategories();
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/categories/{id}")
    public ResponseEntity<CategorieDTO> getCategorieById(@PathVariable Long id) {
        CategorieDTO categorie = categorieService.getCategorieById(id);
        return ResponseEntity.ok(categorie);
    }
    
    @PostMapping("/admin/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createCategorie(@Valid @RequestBody CategorieRequest categorieRequest) {
        try {
            CategorieDTO categorie = categorieService.createCategorie(categorieRequest);
            logger.info("Catégorie créée via API: {}", categorie.getNom());
            return ResponseEntity.ok(ApiResponse.success("Catégorie créée avec succès", categorie));
        } catch (Exception e) {
            logger.error("Erreur lors de la création de la catégorie: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur lors de la création: " + e.getMessage()));
        }
    }
    
    @PutMapping("/admin/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateCategorie(@PathVariable Long id,
                                            @Valid @RequestBody CategorieRequest categorieRequest) {
        try {
            CategorieDTO categorie = categorieService.updateCategorie(id, categorieRequest);
            logger.info("Catégorie mise à jour via API: {}", categorie.getNom());
            return ResponseEntity.ok(ApiResponse.success("Catégorie mise à jour avec succès", categorie));
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour de la catégorie: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur lors de la mise à jour: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/admin/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCategorie(@PathVariable Long id) {
        try {
            categorieService.deleteCategorie(id);
            logger.info("Catégorie supprimée via API: {}", id);
            return ResponseEntity.ok(ApiResponse.success("Catégorie supprimée avec succès"));
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression de la catégorie: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur lors de la suppression: " + e.getMessage()));
        }
    }
}
