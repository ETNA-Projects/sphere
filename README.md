# Sphere - Application de Gestion d'Utilisateurs

Sphere est une application web moderne développée avec **Spring Boot 3** pour le backend et **Next.js 14** pour le frontend. Elle offre un système complet de gestion d'utilisateurs avec authentification JWT, gestion des profils et des adresses.

## 🚀 Fonctionnalités

### 🔐 Authentification & Sécurité
- **Inscription** avec possibilité de créer des comptes administrateur (mode démo)
- **Connexion** avec JWT (Access Token + Refresh Token)
- **Déconnexion** automatique avec nettoyage des tokens
- **Rafraîchissement automatique** des tokens expirés
- **Protection des routes** côté frontend et backend

### 👤 Gestion des Utilisateurs
- **Profil utilisateur** avec modification du nom d'utilisateur
- **Gestion des adresses** (ajout, modification, suppression)
- **Suppression de compte** avec confirmation
- **Liste des utilisateurs** (réservée aux administrateurs)
- **Rôles** : Utilisateur standard et Administrateur

### 🎨 Interface Utilisateur
- **Design moderne** avec Tailwind CSS et shadcn/ui
- **Navbar globale** avec navigation contextuelle
- **Page d'accueil animée** avec Hero dynamique
- **Formulaires validés** avec react-hook-form et zod
- **Notifications** avec Sonner
- **Mode responsive** pour mobile et desktop

## 🔧 Technologies

### Backend
- **Java 21**
- **Spring Boot 3.4.5**
- **Spring Security** (JWT)
- **Spring Data JPA**
- **MySQL**
- **Maven**

### Frontend
- **Next.js 14** (App Router)
- **TypeScript**
- **Tailwind CSS**
- **shadcn/ui**
- **React Hook Form** + **Zod**
- **Framer Motion** (animations)
- **Axios** (requêtes HTTP)

## 📁 Structure du projet

```
Projet Java Springboot/
├── quest_web_java/                  # Backend Spring Boot
│   ├── src/main/java/com/quest/etna/
│   │   ├── config/                  # Configuration JWT, CORS, Sécurité
│   │   ├── controller/              # Contrôleurs REST (User, Address, Auth)
│   │   ├── dto/                     # DTOs (User, Address, Auth)
│   │   ├── exception/               # Exceptions personnalisées
│   │   ├── interfaces/              # Interfaces des services
│   │   ├── model/                   # Entités JPA (User, Address)
│   │   ├── repositories/            # Repositories JPA
│   │   └── service/                 # Services métier
│   └── src/main/resources/
│       └── application.properties   # Configuration BDD
├── frontend/                        # Frontend Next.js
│   ├── src/
│   │   ├── app/                     # Pages et layouts (App Router)
│   │   ├── components/              # Composants réutilisables
│   │   ├── context/                 # Contexte d'authentification
│   │   ├── dto/                     # Types TypeScript
│   │   ├── hooks/                   # Hooks personnalisés
│   │   ├── lib/                     # Utilitaires
│   │   └── services/                # Services API
│   ├── package.json
│   └── tailwind.config.js
└── README.md
```

## ⚙️ Installation & Lancement

### 1. Prérequis

- **Java 21** installé
- **Node.js 18+** et **npm**
- **MySQL** en local ou accessible
- **Maven** (inclus avec `./mvnw`)

### 2. Configuration de la base de données

Créer la base de données MySQL :

```sql
CREATE DATABASE quest_db;
```

Configurer les identifiants dans `quest_web_java/src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/quest_db
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update
```

Si vous utilisez mariaDB :

```properties
spring.datasource.url=jdbc:mariadb://localhost:3306/quest_db
spring.datasource.username=springuser
spring.datasource.password=springpass
spring.datasource.driver-class-name=org.mariadb.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MariaDBDialect
```
Vous devrez également remplacer la dépendance MySQL par MariaDB `quest_web_java/pom.xml` :

		<!-- MySQL -->
		<dependency>
			<groupId>com.mysql</groupId>
			<artifactId>mysql-connector-j</artifactId>
			<scope>runtime</scope>
		</dependency>

Par ceci :
        <!-- MariadDB -->
		<dependency>
			<groupId>org.mariadb.jdbc</groupId>
			<artifactId>mariadb-java-client</artifactId>
			<version>3.3.2</version>
		</dependency>

### 3. Lancement du Backend

```bash
cd quest_web_java

# Compilation
./mvnw clean package -DskipTests

# Lancement
java -jar target/quest_web-0.0.1-SNAPSHOT.jar
```

Le backend sera accessible sur `http://localhost:8090`

### 4. Lancement du Frontend

```bash
cd frontend

# Installation des dépendances
npm install

# Lancement en mode développement
npm run dev
```

Le frontend sera accessible sur `http://localhost:3000`

## 🎯 Guide d'utilisation

### 1. Première connexion

1. **Accédez à** `http://localhost:3000`
2. **Cliquez sur "S'inscrire"**
3. **Créez un compte** (activez le toggle "Administrateur" pour un compte admin)
4. **Connectez-vous** avec vos identifiants

### 2. Gestion du profil

- **Modifier le nom d'utilisateur** : Cliquez sur "Modifier" dans votre profil
- **Gérer les adresses** : Ajoutez, modifiez ou supprimez vos adresses
- **Supprimer le compte** : Bouton de suppression avec confirmation

### 3. Administration (Comptes Admin)

- **Liste des utilisateurs** : Accès via l'onglet "Utilisateurs"
- **Modification des profils** : Édition de tous les utilisateurs
- **Suppression d'utilisateurs** : Gestion complète des comptes

### 4. Navigation

- **Navbar globale** : Toujours accessible avec navigation contextuelle
- **Onglets dynamiques** : "Mon Profil" et "Utilisateurs" (si admin)
- **Indicateur de rôle** : Badge coloré dans la navbar
- **Déconnexion** : Bouton accessible partout

## 🔗 API Endpoints

### Authentification
- `POST /register` - Inscription
- `POST /authenticate` - Connexion
- `POST /auth/refresh` - Rafraîchissement du token
- `GET /me` - Informations utilisateur connecté

### Utilisateurs
- `GET /user` - Liste des utilisateurs
- `GET /user/{id}` - Détails d'un utilisateur
- `GET /user/{id}/full` - Utilisateur avec adresses
- `PUT /user/{id}` - Modification utilisateur
- `PUT /user/{id}/full` - Modification complète
- `DELETE /user/{id}` - Suppression utilisateur

### Adresses
- `GET /address` - Liste des adresses
- `GET /address/{id}` - Détails d'une adresse
- `POST /address` - Création d'adresse
- `PUT /address/{id}` - Modification d'adresse
- `DELETE /address/{id}` - Suppression d'adresse

## 🛡️ Sécurité

### Backend
- **JWT** avec Access Token (25min) et Refresh Token (7 jours)
- **Validation des permissions** sur chaque endpoint
- **Hashage des mots de passe** avec BCrypt
- **CORS** configuré pour le frontend

### Frontend
- **Intercepteurs Axios** pour l'injection automatique des tokens
- **Rafraîchissement automatique** des tokens expirés
- **Protection des routes** avec redirection automatique
- **Nettoyage des tokens** à la déconnexion

## 🎨 Design & UX

- **Interface moderne** avec composants shadcn/ui
- **Formulaires intelligents** avec validation en temps réel
- **Notifications contextuelles** pour les actions utilisateur (Toaster)
- **Design responsive** adapté à tous les écrans
- **Thème cohérent** avec variables CSS personnalisées

## 🚀 Fonctionnalités avancées

### Gestion d'état
- **Contexte d'authentification** global
- **Synchronisation automatique** des données utilisateur
- **Gestion des erreurs** avec retry automatique

### Validation
- **Schémas Zod** pour la validation côté client
- **Validation Bean** côté serveur
- **Messages d'erreur** contextuels

## 👥 Rôles et Permissions

### Utilisateur Standard
- ✅ Voir et modifier son profil
- ✅ Gérer ses adresses
- ✅ Supprimer son compte
- ✅ Accès aux autres utilisateurs
- ❌ Modifier tous les profils
- ❌ Supprimer tous les comptes

### Administrateur
- ✅ Toutes les permissions utilisateur
- ✅ Voir la liste de tous les utilisateurs
- ✅ Modifier tous les profils
- ✅ Supprimer tous les comptes
- ✅ Accès à l'interface d'administration

## 🔧 Développement

### Scripts disponibles (Frontend)
```bash
npm run dev          # Développement
npm run build        # Build de production
npm run start        # Serveur de production
npm run lint         # Linting
```

### Scripts disponibles (Backend)
```bash
./mvnw clean         # Nettoyage
./mvnw compile       # Compilation
./mvnw test          # Tests
./mvnw package       # Package JAR
```

## ✍️ Auteurs

**Luis DOUDEAU** & **Jonathan JORY**  
Projet ETNA – Développement d'API REST avec Spring Boot et Frontend React/Next.js

---

*Application développée dans le cadre du cursus ETNA pour l'apprentissage des technologies web modernes.*


