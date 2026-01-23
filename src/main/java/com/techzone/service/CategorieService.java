package com.techzone.service;

import com.techzone.dto.CategorieDTO;
import com.techzone.dto.CategorieRequest;
import com.techzone.entity.Categorie;
import com.techzone.repository.CategorieRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategorieService {
    
    private static final Logger logger = LoggerFactory.getLogger(CategorieService.class);
    
    @Autowired
    private CategorieRepository categorieRepository;
    
    public List<CategorieDTO> getAllCategories() {
        return categorieRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public CategorieDTO getCategorieById(Long id) {
        Categorie categorie = categorieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée avec l'id: " + id));
        return convertToDTO(categorie);
    }
    
    @Transactional
    public CategorieDTO createCategorie(CategorieRequest categorieRequest) {
        
        if (categorieRepository.existsByNom(categorieRequest.getNom())) {
            throw new RuntimeException("Une catégorie avec ce nom existe déjà");
        }
        
        Categorie categorie = new Categorie();
        categorie.setNom(categorieRequest.getNom());
        categorie.setDescription(categorieRequest.getDescription());
        
        Categorie savedCategorie = categorieRepository.save(categorie);
        logger.info("Catégorie créée: {}", savedCategorie.getNom());
        
        return convertToDTO(savedCategorie);
    }
    
    @Transactional
    public CategorieDTO updateCategorie(Long id, CategorieRequest categorieRequest) {
        Categorie categorie = categorieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée avec l'id: " + id));
        
        
        if (!categorie.getNom().equals(categorieRequest.getNom()) &&
            categorieRepository.existsByNom(categorieRequest.getNom())) {
            throw new RuntimeException("Une catégorie avec ce nom existe déjà");
        }
        
        categorie.setNom(categorieRequest.getNom());
        categorie.setDescription(categorieRequest.getDescription());
        
        Categorie updatedCategorie = categorieRepository.save(categorie);
        logger.info("Catégorie mise à jour: {}", updatedCategorie.getNom());
        
        return convertToDTO(updatedCategorie);
    }
    
    @Transactional
    public void deleteCategorie(Long id) {
        Categorie categorie = categorieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée avec l'id: " + id));
        
        
        if (!categorie.getProduits().isEmpty()) {
            throw new RuntimeException("Impossible de supprimer la catégorie: elle contient des produits");
        }
        
        categorieRepository.delete(categorie);
        logger.info("Catégorie supprimée: {}", categorie.getNom());
    }
    
    private CategorieDTO convertToDTO(Categorie categorie) {
        CategorieDTO dto = new CategorieDTO();
        dto.setId(categorie.getId());
        dto.setNom(categorie.getNom());
        dto.setDescription(categorie.getDescription());
        return dto;
    }
}
