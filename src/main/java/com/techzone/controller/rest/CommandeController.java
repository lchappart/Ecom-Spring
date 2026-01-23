package com.techzone.controller.rest;

import com.techzone.dto.ApiResponse;
import com.techzone.dto.CommandeDTO;
import com.techzone.entity.Commande.StatutCommande;
import com.techzone.security.UserPrincipal;
import com.techzone.service.CommandeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CommandeController {
    
    private static final Logger logger = LoggerFactory.getLogger(CommandeController.class);
    
    @Autowired
    private CommandeService commandeService;
    
    @PostMapping("/user/commandes")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> createCommande(Authentication authentication) {
        try {
            Long userId = getUserId(authentication);
            CommandeDTO commande = commandeService.createCommande(userId);
            logger.info("Commande créée via API pour l'utilisateur {}", userId);
            return ResponseEntity.ok(ApiResponse.success("Commande créée avec succès", commande));
        } catch (Exception e) {
            logger.error("Erreur lors de la création de la commande: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur lors de la création: " + e.getMessage()));
        }
    }
    
    @GetMapping("/user/commandes")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Page<CommandeDTO>> getMyCommandes(Authentication authentication,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "10") int size) {
        Long userId = getUserId(authentication);
        Pageable pageable = PageRequest.of(page, size);
        Page<CommandeDTO> commandes = commandeService.getCommandesByUser(userId, pageable);
        return ResponseEntity.ok(commandes);
    }
    
    @GetMapping("/user/commandes/{commandeId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<CommandeDTO> getCommandeById(@PathVariable Long commandeId,
                                                      Authentication authentication) {
        CommandeDTO commande = commandeService.getCommandeById(commandeId);
        
        Long userId = getUserId(authentication);
        if (!commande.getUtilisateurId().equals(userId) && !isAdmin(authentication)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(commande);
    }
    
    @GetMapping("/admin/commandes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<CommandeDTO>> getAllCommandes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CommandeDTO> commandes = commandeService.getAllCommandes(pageable);
        return ResponseEntity.ok(commandes);
    }
    
    @GetMapping("/admin/commandes/{commandeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CommandeDTO> getCommandeByIdAdmin(@PathVariable Long commandeId) {
        CommandeDTO commande = commandeService.getCommandeById(commandeId);
        return ResponseEntity.ok(commande);
    }
    
    @PutMapping("/admin/commandes/{commandeId}/statut")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateStatutCommande(@PathVariable Long commandeId,
                                                  @RequestParam StatutCommande statut) {
        try {
            CommandeDTO commande = commandeService.updateStatutCommande(commandeId, statut);
            logger.info("Statut de la commande {} mis à jour via API: {}", commandeId, statut);
            return ResponseEntity.ok(ApiResponse.success("Statut mis à jour avec succès", commande));
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour du statut: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Erreur lors de la mise à jour: " + e.getMessage()));
        }
    }
    
    private Long getUserId(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getId();
    }
    
    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
