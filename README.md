# TechZone E-Commerce Platform

Plateforme e-commerce développée avec Spring Boot pour la boutique TechZone, spécialisée dans la vente de produits high-tech.

## 📋 Description du projet

Cette application web complète (backend + interface web) permet de gérer un catalogue de produits high-tech avec :
- Authentification et autorisation basées sur JWT avec rôles ADMIN et USER
- Gestion des produits et catégories
- Panier d'achat et système de commandes
- Interfaces séparées pour les administrateurs et les utilisateurs
- API REST documentée avec Swagger

## 🛠️ Stack technique

### Backend
- **Java 17+**
- **Spring Boot 3.2.0**
- **Spring Web** (REST + MVC)
- **Spring Data JPA**
- **Spring Security** avec JWT
- **H2 Database** (développement)
- **Maven** (gestion des dépendances)
- **Thymeleaf** (templates côté serveur)

### Sécurité
- **Spring Security** pour l'authentification
- **JWT (JSON Web Tokens)** pour l'autorisation
- **BCrypt** pour le hachage des mots de passe
- Rôles : **ADMIN** et **USER**

### Interface Web
- **HTML5, CSS3**
- **Thymeleaf** pour les templates
- **JavaScript** pour les interactions

### Outils et fonctionnalités avancées
- **Swagger/OpenAPI** pour la documentation de l'API
- **Logs structurés** avec SLF4J
- **Validation des données** avec Bean Validation

## 📁 Architecture du projet

```
src/main/java/com/techzone/
├── entity/              # Entités JPA (Produit, Catégorie, Utilisateur, Commande, etc.)
├── repository/          # Interfaces Spring Data JPA
├── service/             # Logique métier (services)
├── controller/
│   ├── rest/            # Contrôleurs REST pour l'API
│   └── mvc/             # Contrôleurs MVC pour les pages Thymeleaf
├── dto/                 # Objets de transfert de données
├── security/            # Configuration Spring Security, JWT, filtres
└── config/              # Configurations (Swagger, Data Initializer)
```

### Principes d'architecture
- **Séparation claire des responsabilités** : logique métier dans les services, pas dans les contrôleurs
- **Validation des données** : annotations Bean Validation sur les DTOs
- **Gestion globale des exceptions** : handler global pour des réponses cohérentes
- **DTOs** : objets de transfert pour isoler les entités JPA de l'API

## 🚀 Instructions de lancement

### Prérequis
- Java 17 ou supérieur
- Maven 3.6+

### Lancement local

1. **Cloner le projet**
```bash
git clone <url-du-repo>
cd Ecom-Spring
```

2. **Compiler et lancer l'application**
```bash
mvn clean install
mvn spring-boot:run
```

3. **Accéder à l'application**
- Application web : http://localhost:8080
- Console H2 : http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:techzone_db`
  - Username: `sa`
  - Password: (vide)
- Swagger UI : http://localhost:8080/swagger-ui.html
- API Docs : http://localhost:8080/api-docs

## 👥 Comptes de test

### Administrateurs (ADMIN)
1. **Admin Principal**
   - Email: `admin@techzone.com`
   - Mot de passe: `Admin123!`

2. **Admin Secondaire**
   - Email: `admin2@techzone.com`
   - Mot de passe: `Admin123!`

### Utilisateurs (USER)
1. **Jean Dupont**
   - Email: `jean.dupont@example.com`
   - Mot de passe: `User123!`

2. **Marie Martin**
   - Email: `marie.martin@example.com`
   - Mot de passe: `User123!`

3. **Pierre Bernard**
   - Email: `pierre.bernard@example.com`
   - Mot de passe: `User123!`

## 🔐 Authentification JWT

### Inscription
```bash
POST /api/auth/register
Content-Type: application/json

{
  "nom": "Nom",
  "prenom": "Prénom",
  "email": "email@example.com",
  "password": "MotDePasse123!"
}
```

### Connexion
```bash
POST /api/auth/login
Content-Type: application/json

{
  "email": "email@example.com",
  "password": "MotDePasse123!"
}
```

**Réponse :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "email": "email@example.com",
  "roles": ["USER"]
}
```

### Utilisation du token
Ajouter le header dans les requêtes suivantes :
```
Authorization: Bearer <token>
```

**Durée de vie du token :** 30 minutes

## 📡 Endpoints API principaux

### Public (sans authentification)
- `POST /api/auth/register` - Inscription
- `POST /api/auth/login` - Connexion
- `GET /api/produits` - Liste des produits (pagination)
- `GET /api/produits/{id}` - Détail d'un produit
- `GET /api/produits/categorie/{id}` - Produits par catégorie
- `GET /api/produits/en-stock` - Produits en stock
- `GET /api/produits/promotion` - Produits en promotion
- `GET /api/categories` - Liste des catégories

### USER (authentifié)
- `GET /api/user/panier` - Contenu du panier
- `POST /api/user/panier` - Ajouter au panier
- `PUT /api/user/panier/{produitId}` - Modifier quantité
- `DELETE /api/user/panier/{produitId}` - Retirer du panier
- `POST /api/user/commandes` - Créer une commande
- `GET /api/user/commandes` - Mes commandes
- `GET /api/user/commandes/{id}` - Détail d'une commande

### ADMIN (rôle ADMIN requis)
- `POST /api/admin/produits` - Créer un produit
- `PUT /api/admin/produits/{id}` - Modifier un produit
- `DELETE /api/admin/produits/{id}` - Supprimer un produit
- `PUT /api/admin/produits/{id}/stock` - Modifier le statut de stock
- `POST /api/admin/categories` - Créer une catégorie
- `PUT /api/admin/categories/{id}` - Modifier une catégorie
- `DELETE /api/admin/categories/{id}` - Supprimer une catégorie
- `GET /api/admin/commandes` - Toutes les commandes
- `PUT /api/admin/commandes/{id}/statut` - Modifier le statut d'une commande

## 🌐 Interfaces Web

### Interface USER
- `/login` - Page de connexion
- `/register` - Page d'inscription
- `/user/catalogue` - Catalogue produits avec filtres et pagination
- `/user/produit/{id}` - Détail d'un produit
- `/user/panier` - Panier d'achat
- `/user/commandes` - Historique des commandes

### Interface ADMIN
- `/admin` - Accueil administration
- `/admin/produits` - Gestion des produits (CRUD)
- `/admin/categories` - Gestion des catégories (CRUD)
- `/admin/commandes` - Gestion des commandes

## 📊 Modèle de données

### Entités principales
- **Utilisateur** : nom, prénom, email, password, rôles
- **Rôle** : ADMIN, USER
- **Produit** : nom, description, prix, statut stock, promotion, catégorie
- **Catégorie** : nom, description
- **Commande** : date, statut, montant total, utilisateur
- **LigneCommande** : quantité, prix unitaire, sous-total, produit, commande

### Relations
- Utilisateur ↔ Rôle (Many-to-Many)
- Catégorie ↔ Produit (One-to-Many)
- Utilisateur ↔ Commande (One-to-Many)
- Commande ↔ LigneCommande (One-to-Many)
- Produit ↔ LigneCommande (Many-to-One)

## 🧪 Tests

### Tests unitaires
Les tests unitaires sont disponibles dans `src/test/java/` :
- Tests des services avec JUnit et Mockito
- Tests de sécurité avec Spring Security Test

### Exécuter les tests
```bash
mvn test
```

## 📝 Collection Postman

Une collection Postman est disponible avec :
- Endpoints d'authentification (inscription, login)
- Endpoints sécurisés ADMIN et USER
- Exemples de requêtes avec JWT dans les headers

**Note :** La collection Postman doit être créée et exportée depuis Postman.

## 📚 Documentation API

La documentation Swagger/OpenAPI est accessible via :
- **Swagger UI** : http://localhost:8080/swagger-ui.html
- **API Docs JSON** : http://localhost:8080/api-docs

La documentation inclut :
- Tous les endpoints disponibles
- Paramètres requis
- Exemples de requêtes/réponses
- Authentification JWT

## 🔍 Logs

Les logs sont configurés pour afficher :
- Les opérations importantes (connexion, commandes)
- Les erreurs avec stack traces
- Les requêtes SQL (en mode développement)

**Niveau de log :** DEBUG pour `com.techzone` et `org.springframework.security`

## 🎯 Fonctionnalités implémentées

### ✅ Obligatoires
- [x] Authentification JWT avec rôles ADMIN et USER
- [x] Interface ADMIN (CRUD produits, catégories, gestion stock, visualisation commandes)
- [x] Interface USER (catalogue, panier, commandes, historique)
- [x] Pagination du catalogue produits
- [x] Filtres produits (catégorie, stock, promotion)
- [x] Gestion du panier
- [x] Système de commandes
- [x] Validation des données
- [x] Gestion globale des exceptions

### ✅ Fonctionnalités avancées (au moins 2)
- [x] **Swagger/OpenAPI** : Documentation complète de l'API
- [x] **Logs structurés** : Logging avec SLF4J pour les opérations importantes
- [x] **Design amélioré** : CSS moderne et responsive
- [x] **Tests unitaires** : Tests avec JUnit et Mockito

## 🤖 Utilisation de l'Intelligence Artificielle

Ce projet a été développé avec l'assistance de l'IA (Claude via Cursor) pour :
- Génération du code initial
- Structuration de l'architecture
- Documentation et commentaires
- Optimisation du code

**Outils IA utilisés :**
- Cursor IDE avec Claude
- Génération de code assistée
- Suggestions et corrections automatiques

## 📄 Licence

Ce projet est développé dans le cadre d'un projet pédagogique.

## 👨‍💻 Auteurs

Projet réalisé par un groupe de 3 étudiants.

---

**Date de création :** Janvier 2025  
**Version :** 1.0.0
