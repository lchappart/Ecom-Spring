package com.techzone.service;

import com.techzone.dto.ProduitDTO;
import com.techzone.entity.Categorie;
import com.techzone.entity.Produit;
import com.techzone.repository.CategorieRepository;
import com.techzone.repository.ProduitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProduitServiceTest {
    
    @Mock
    private ProduitRepository produitRepository;
    
    @Mock
    private CategorieRepository categorieRepository;
    
    @InjectMocks
    private ProduitService produitService;
    
    private Categorie categorie;
    private Produit produit;
    
    @BeforeEach
    void setUp() {
        categorie = new Categorie();
        categorie.setId(1L);
        categorie.setNom("PC");
        
        produit = new Produit();
        produit.setId(1L);
        produit.setNom("Laptop Pro");
        produit.setPrix(new BigDecimal("1299.99"));
        produit.setStatutStock(Produit.StatutStock.EN_STOCK);
        produit.setEnPromotion(false);
        produit.setCategorie(categorie);
    }
    
    @Test
    void testGetAllProduits() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Produit> produitPage = new PageImpl<>(Arrays.asList(produit));
        when(produitRepository.findAll(pageable)).thenReturn(produitPage);
        
        Page<ProduitDTO> result = produitService.getAllProduits(pageable);
        
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Laptop Pro", result.getContent().get(0).getNom());
        verify(produitRepository, times(1)).findAll(pageable);
    }
    
    @Test
    void testGetProduitById() {
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
        
        ProduitDTO result = produitService.getProduitById(1L);
        
        assertNotNull(result);
        assertEquals("Laptop Pro", result.getNom());
        assertEquals(new BigDecimal("1299.99"), result.getPrix());
        verify(produitRepository, times(1)).findById(1L);
    }
    
    @Test
    void testGetProduitByIdNotFound() {
        when(produitRepository.findById(999L)).thenReturn(Optional.empty());
        
        assertThrows(RuntimeException.class, () -> {
            produitService.getProduitById(999L);
        });
    }
}
