package com.techzone.controller.mvc;

import com.techzone.dto.ProduitDTO;
import com.techzone.security.UserPrincipal;
import com.techzone.service.CategorieService;
import com.techzone.service.PanierService;
import com.techzone.service.ProduitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private ProduitService produitService;
    
    @Autowired
    private CategorieService categorieService;
    
    @Autowired
    private PanierService panierService;
    
    @GetMapping("/catalogue")
    public String catalogue(Model model,
                           Authentication authentication,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "12") int size,
                           @RequestParam(required = false) Long categorieId,
                           @RequestParam(required = false) Boolean enStock,
                           @RequestParam(required = false) Boolean enPromotion) {
        
        Long userId = getUserId(authentication);
        Pageable pageable = PageRequest.of(page, size);
        Page<ProduitDTO> produits;
        
        
        if (categorieId != null) {
            produits = produitService.getProduitsByCategorie(categorieId, pageable);
        } else if (enStock != null && enStock) {
            produits = produitService.getProduitsEnStock(pageable);
        } else if (enPromotion != null && enPromotion) {
            produits = produitService.getProduitsEnPromotion(pageable);
        } else {
            produits = produitService.getAllProduits(pageable);
        }
        
        model.addAttribute("produits", produits);
        model.addAttribute("categories", categorieService.getAllCategories());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", produits.getTotalPages());
        model.addAttribute("panierCount", panierService.getPanier(userId).size());
        
        return "user/catalogue";
    }
    
    @GetMapping("/produit/{id}")
    public String produitDetail(@PathVariable Long id,
                               Model model,
                               Authentication authentication) {
        ProduitDTO produit = produitService.getProduitById(id);
        Long userId = getUserId(authentication);
        
        model.addAttribute("produit", produit);
        model.addAttribute("panierCount", panierService.getPanier(userId).size());
        
        return "user/produit-detail";
    }
    
    @GetMapping("/panier")
    public String panier(Model model, Authentication authentication) {
        Long userId = getUserId(authentication);
        
        model.addAttribute("panierItems", panierService.getPanier(userId));
        model.addAttribute("total", panierService.getTotalPanier(userId));
        
        return "user/panier";
    }
    
    @GetMapping("/commandes")
    public String commandes(Model model,
                           Authentication authentication,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size) {
        
        
        Long userId = getUserId(authentication);
        model.addAttribute("panierCount", panierService.getPanier(userId).size());
        
        return "user/commandes";
    }
    
    private Long getUserId(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getId();
    }
}
