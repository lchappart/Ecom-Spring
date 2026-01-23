package com.techzone.repository;

import com.techzone.entity.Commande;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommandeRepository extends JpaRepository<Commande, Long> {
    
    List<Commande> findByUtilisateurId(Long utilisateurId);
    
    Page<Commande> findByUtilisateurId(Long utilisateurId, Pageable pageable);
    
    Page<Commande> findAll(Pageable pageable);
}
