package com.techzone.repository;

import com.techzone.entity.Produit;
import com.techzone.entity.Produit.StatutStock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {
    
    Page<Produit> findAll(Pageable pageable);
    
    Page<Produit> findByCategorieId(Long categorieId, Pageable pageable);
    
    Page<Produit> findByStatutStock(StatutStock statut, Pageable pageable);
    
    Page<Produit> findByEnPromotion(Boolean enPromotion, Pageable pageable);
    
    Page<Produit> findByCategorieIdAndStatutStock(Long categorieId, StatutStock statut, Pageable pageable);
    
    Page<Produit> findByCategorieIdAndEnPromotion(Long categorieId, Boolean enPromotion, Pageable pageable);
    
    @Query("SELECT p FROM Produit p WHERE LOWER(p.nom) LIKE LOWER(CONCAT('%', :nom, '%'))")
    Page<Produit> searchByNom(@Param("nom") String nom, Pageable pageable);
}
