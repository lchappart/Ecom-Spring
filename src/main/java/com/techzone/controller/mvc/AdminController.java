package com.techzone.controller.mvc;

import com.techzone.dto.CategorieDTO;
import com.techzone.dto.ProduitDTO;
import com.techzone.service.CategorieService;
import com.techzone.service.ProduitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    @Autowired
    private ProduitService produitService;
    
    @Autowired
    private CategorieService categorieService;
    
    @GetMapping
    public String adminHome() {
        return "redirect:/admin/produits";
    }
    
    @GetMapping("/produits")
    public String produits(Model model,
                          @RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ProduitDTO> produits = produitService.getAllProduits(pageable);
        
        model.addAttribute("produits", produits);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", produits.getTotalPages());
        model.addAttribute("categories", categorieService.getAllCategories());
        
        return "admin/produits";
    }
    
    @GetMapping("/produits/form")
    public String produitForm(@RequestParam(required = false) Long id, Model model) {
        if (id != null) {
            ProduitDTO produit = produitService.getProduitById(id);
            model.addAttribute("produit", produit);
        }
        model.addAttribute("categories", categorieService.getAllCategories());
        return "admin/produit-form";
    }
    
    @GetMapping("/categories")
    public String categories(Model model) {
        List<CategorieDTO> categories = categorieService.getAllCategories();
        model.addAttribute("categories", categories);
        return "admin/categories";
    }
    
    @GetMapping("/categories/form")
    public String categorieForm(@RequestParam(required = false) Long id, Model model) {
        if (id != null) {
            CategorieDTO categorie = categorieService.getCategorieById(id);
            model.addAttribute("categorie", categorie);
        }
        return "admin/categorie-form";
    }
    
    @GetMapping("/commandes")
    public String commandes(Model model,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size) {
        
        
        model.addAttribute("currentPage", page);
        return "admin/commandes";
    }
    
    @GetMapping("/commandes/{id}")
    public String commandeDetail(@PathVariable Long id, Model model) {
        
        
        model.addAttribute("commandeId", id);
        return "admin/commande-detail";
    }
}
