package com.techzone.config;

import com.techzone.entity.*;
import com.techzone.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    
    @Autowired
    private CategorieRepository categorieRepository;
    
    @Autowired
    private ProduitRepository produitRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        
        initializeRoles();
        
        
        initializeUsers();
        
        
        initializeCategories();
        
        
        initializeProduits();
        
        logger.info("Données de test initialisées avec succès");
    }
    
    private void initializeRoles() {
        if (roleRepository.count() == 0) {
            Role adminRole = new Role();
            adminRole.setName(Role.RoleName.ADMIN);
            roleRepository.save(adminRole);
            
            Role userRole = new Role();
            userRole.setName(Role.RoleName.USER);
            roleRepository.save(userRole);
            
            logger.info("Rôles créés: ADMIN, USER");
        }
    }
    
    private void initializeUsers() {
        if (utilisateurRepository.count() == 0) {
            Role adminRole = roleRepository.findByName(Role.RoleName.ADMIN).orElseThrow();
            Role userRole = roleRepository.findByName(Role.RoleName.USER).orElseThrow();
            
            
            Utilisateur admin1 = new Utilisateur();
            admin1.setNom("Admin");
            admin1.setPrenom("Principal");
            admin1.setEmail("admin@techzone.com");
            admin1.setPassword(passwordEncoder.encode("Admin123!"));
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);
            admin1.setRoles(adminRoles);
            utilisateurRepository.save(admin1);
            
            Utilisateur admin2 = new Utilisateur();
            admin2.setNom("Admin");
            admin2.setPrenom("Secondaire");
            admin2.setEmail("admin2@techzone.com");
            admin2.setPassword(passwordEncoder.encode("Admin123!"));
            admin2.setRoles(adminRoles);
            utilisateurRepository.save(admin2);
            
            
            Utilisateur user1 = new Utilisateur();
            user1.setNom("Dupont");
            user1.setPrenom("Jean");
            user1.setEmail("jean.dupont@example.com");
            user1.setPassword(passwordEncoder.encode("User123!"));
            Set<Role> userRoles = new HashSet<>();
            userRoles.add(userRole);
            user1.setRoles(userRoles);
            utilisateurRepository.save(user1);
            
            Utilisateur user2 = new Utilisateur();
            user2.setNom("Martin");
            user2.setPrenom("Marie");
            user2.setEmail("marie.martin@example.com");
            user2.setPassword(passwordEncoder.encode("User123!"));
            user2.setRoles(userRoles);
            utilisateurRepository.save(user2);
            
            Utilisateur user3 = new Utilisateur();
            user3.setNom("Bernard");
            user3.setPrenom("Pierre");
            user3.setEmail("pierre.bernard@example.com");
            user3.setPassword(passwordEncoder.encode("User123!"));
            user3.setRoles(userRoles);
            utilisateurRepository.save(user3);
            
            logger.info("Utilisateurs créés: 2 ADMIN, 3 USER");
        }
    }
    
    private void initializeCategories() {
        if (categorieRepository.count() == 0) {
            Categorie pc = new Categorie();
            pc.setNom("PC et Ordinateurs");
            pc.setDescription("Ordinateurs de bureau, portables, stations de travail");
            categorieRepository.save(pc);
            
            Categorie smartphones = new Categorie();
            smartphones.setNom("Smartphones");
            smartphones.setDescription("Téléphones intelligents et accessoires");
            categorieRepository.save(smartphones);
            
            Categorie accessoires = new Categorie();
            accessoires.setNom("Accessoires");
            accessoires.setDescription("Accessoires informatiques et high-tech");
            categorieRepository.save(accessoires);
            
            Categorie gaming = new Categorie();
            gaming.setNom("Gaming");
            gaming.setDescription("Équipements et accessoires de gaming");
            categorieRepository.save(gaming);
            
            logger.info("Catégories créées: PC, Smartphones, Accessoires, Gaming");
        }
    }
    
    private void initializeProduits() {
        if (produitRepository.count() == 0) {
            Categorie pc = categorieRepository.findByNom("PC et Ordinateurs").orElseThrow();
            Categorie smartphones = categorieRepository.findByNom("Smartphones").orElseThrow();
            Categorie accessoires = categorieRepository.findByNom("Accessoires").orElseThrow();
            Categorie gaming = categorieRepository.findByNom("Gaming").orElseThrow();
            
            
            createProduit("Laptop Pro 15\"", "Ordinateur portable haute performance", 
                    "Écran 15 pouces, Intel i7, 16GB RAM, SSD 512GB", 
                    new BigDecimal("1299.99"), Produit.StatutStock.EN_STOCK, false, pc);
            
            createProduit("Desktop Power", "PC de bureau puissant", 
                    "Intel i9, 32GB RAM, RTX 4070, SSD 1TB", 
                    new BigDecimal("2499.99"), Produit.StatutStock.EN_STOCK, true, pc);
            
            createProduit("Laptop Ultra Slim", "Portable ultra-léger", 
                    "13 pouces, Intel i5, 8GB RAM, SSD 256GB", 
                    new BigDecimal("899.99"), Produit.StatutStock.EN_STOCK, false, pc);
            
            
            createProduit("SmartPhone Pro Max", "Smartphone haut de gamme", 
                    "Écran 6.7\", 256GB, Appareil photo 108MP", 
                    new BigDecimal("1199.99"), Produit.StatutStock.EN_STOCK, false, smartphones);
            
            createProduit("SmartPhone Standard", "Smartphone milieu de gamme", 
                    "Écran 6.1\", 128GB, Appareil photo 64MP", 
                    new BigDecimal("599.99"), Produit.StatutStock.EN_STOCK, true, smartphones);
            
            createProduit("SmartPhone Budget", "Smartphone économique", 
                    "Écran 5.8\", 64GB, Appareil photo 48MP", 
                    new BigDecimal("299.99"), Produit.StatutStock.EN_RUPTURE, false, smartphones);
            
            
            createProduit("Souris Sans Fil", "Souris ergonomique sans fil", 
                    "Connexion Bluetooth, batterie rechargeable", 
                    new BigDecimal("49.99"), Produit.StatutStock.EN_STOCK, false, accessoires);
            
            createProduit("Clavier Mécanique", "Clavier gaming mécanique", 
                    "Rétroéclairage RGB, switches mécaniques", 
                    new BigDecimal("129.99"), Produit.StatutStock.EN_STOCK, true, accessoires);
            
            createProduit("Webcam HD", "Webcam haute définition", 
                    "1080p, micro intégré, autofocus", 
                    new BigDecimal("79.99"), Produit.StatutStock.EN_STOCK, false, accessoires);
            
            createProduit("Casque Audio Pro", "Casque audio professionnel", 
                    "Réduction de bruit active, Bluetooth 5.0", 
                    new BigDecimal("199.99"), Produit.StatutStock.EN_STOCK, false, accessoires);
            
            
            createProduit("Souris Gaming RGB", "Souris gaming haute précision", 
                    "16000 DPI, RGB, 8 boutons programmables", 
                    new BigDecimal("89.99"), Produit.StatutStock.EN_STOCK, false, gaming);
            
            createProduit("Clavier Gaming", "Clavier gaming rétroéclairé", 
                    "Switches mécaniques, RGB, anti-ghosting", 
                    new BigDecimal("149.99"), Produit.StatutStock.EN_STOCK, true, gaming);
            
            createProduit("Écran Gaming 27\"", "Moniteur gaming 144Hz", 
                    "27 pouces, 144Hz, QHD, FreeSync", 
                    new BigDecimal("399.99"), Produit.StatutStock.EN_STOCK, false, gaming);
            
            createProduit("Manette Gaming", "Manette sans fil pour PC", 
                    "Vibration, sticks analogiques, batterie rechargeable", 
                    new BigDecimal("69.99"), Produit.StatutStock.EN_RUPTURE, false, gaming);
            
            logger.info("Produits créés: 14 produits");
        }
    }
    
    private void createProduit(String nom, String descriptionCourte, String description,
                               BigDecimal prix, Produit.StatutStock statut, 
                               Boolean enPromotion, Categorie categorie) {
        Produit produit = new Produit();
        produit.setNom(nom);
        produit.setDescriptionCourte(descriptionCourte);
        produit.setDescription(description);
        produit.setPrix(prix);
        produit.setStatutStock(statut);
        produit.setEnPromotion(enPromotion);
        produit.setCategorie(categorie);
        produitRepository.save(produit);
    }
}
