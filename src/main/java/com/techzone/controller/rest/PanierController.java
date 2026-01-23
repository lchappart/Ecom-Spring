package com.techzone.controller.rest;

import com.techzone.dto.ApiResponse;
import com.techzone.dto.PanierItemDTO;
import com.techzone.security.UserPrincipal;
import com.techzone.service.PanierService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PanierController {
    
    private static final Logger logger = LoggerFactory.getLogger(PanierController.class);
    
    @Autowired
    private PanierService panierService;
    
    @GetMapping("/panier")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<PanierItemDTO>> getPanier(Authentication authentication) {
        Long userId = getUserId(authentication);
        List<PanierItemDTO> panier = panierService.getPanier(userId);
        return ResponseEntity.ok(panier);
    }
    
    @PostMapping("/panier")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> addToPanier(@RequestParam Long produitId,
                                        @RequestParam(defaultValue = "1") Integer quantite,
                                        Authentication authentication) {
        try {
            Long userId = getUserId(authentication);
            String message = panierService.addToPanier(userId, produitId, quantite);
            logger.info("Produit {} ajouté au panier de l'utilisateur {}", produitId, userId);
            return ResponseEntity.ok(ApiResponse.success(message));
        } catch (Exception e) {
            logger.error("Erreur lors de l'ajout au panier: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/panier/{produitId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> removeFromPanier(@PathVariable Long produitId,
                                              Authentication authentication) {
        try {
            Long userId = getUserId(authentication);
            panierService.removeFromPanier(userId, produitId);
            logger.info("Produit {} retiré du panier de l'utilisateur {}", produitId, userId);
            return ResponseEntity.ok(ApiResponse.success("Produit retiré du panier"));
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression du panier: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur: " + e.getMessage()));
        }
    }
    
    @PutMapping("/panier/{produitId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> updateQuantite(@PathVariable Long produitId,
                                           @RequestParam Integer quantite,
                                           Authentication authentication) {
        try {
            Long userId = getUserId(authentication);
            panierService.updateQuantite(userId, produitId, quantite);
            logger.info("Quantité mise à jour pour le produit {} dans le panier de l'utilisateur {}", produitId, userId);
            return ResponseEntity.ok(ApiResponse.success("Quantité mise à jour"));
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour de la quantité: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/panier")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> clearPanier(Authentication authentication) {
        try {
            Long userId = getUserId(authentication);
            panierService.clearPanier(userId);
            logger.info("Panier vidé pour l'utilisateur {}", userId);
            return ResponseEntity.ok(ApiResponse.success("Panier vidé"));
        } catch (Exception e) {
            logger.error("Erreur lors du vidage du panier: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur: " + e.getMessage()));
        }
    }
    
    @GetMapping("/panier/total")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<BigDecimal> getTotalPanier(Authentication authentication) {
        Long userId = getUserId(authentication);
        BigDecimal total = panierService.getTotalPanier(userId);
        return ResponseEntity.ok(total);
    }
    
    private Long getUserId(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getId();
    }
}
