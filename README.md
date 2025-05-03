# Quest Web Java - API REST Spring Boot

Ce projet est une API REST développée avec **Spring Boot 3**, utilisant une base de données **MySQL** et couvrant trois étapes de progression :

- Étape 1 : Initialisation du projet et configuration de base
- Étape 2 : Ajout de l'entité `User`, mapping JPA, DTOs, controller `/register`
- Étape 3 : Sécurité avec Spring Security + JWT, endpoints `/authenticate` et `/me`

## 🔧 Technologies

- Java 21
- Spring Boot 3.4.5
- Spring Data JPA
- Spring Security (JWT)
- MySQL
- Maven

## 📁 Structure du projet

```
quest_web_java/
├── src/
│   └── main/
│       └── java/com/quest/etna/
│           ├── config/               # Configuration de sécurité, JWT
│           ├── controller/           # Contrôleurs REST
│           ├── dto/                  # Objets de transfert de données
│           ├── model/                # Entités JPA
│           ├── repositories/         # Interfaces JPA Repository
│           └── service/              # Services liés à la sécurité
├── src/main/resources/
│   └── application.properties        # Configuration base de données
├── pom.xml                           # Dépendances Maven
└── README.md
```

## ⚙️ Installation & Exécution

### 1. Prérequis

- Java 21 installé
- Maven (`./mvnw`) prêt à l’emploi
- MySQL en local ou accessible avec les identifiants définis dans `application.properties`

### 2. Configuration

Créer la base de données `quest_db` (ou autre selon le fichier de config) et renseigner vos identifiants dans :

```properties
# src/main/resources/application.properties

spring.datasource.url=jdbc:mysql://localhost:3306/quest_db
spring.datasource.username=root
spring.datasource.password=yourpassword
```

### 3. Lancer le projet

```bash
# Nettoyage + compilation
./mvnw clean package -DskipTests

# Exécution
java -jar target/quest_web-0.0.1-SNAPSHOT.jar
```

L’API sera accessible sur `http://localhost:8090`.

## ✅ Étapes couvertes

### Étape 1 : Initialisation

- Création d’un projet Spring Boot via Spring Initializr
- Configuration de la base de données MySQL
- Lancement du projet avec `/actuator/health` (test de vie)

### Étape 2 : Création de l'entité `User`

- Création de l'entité `User` avec :
  - `id`, `username`, `password`, `role`, `creationDate`, `updatedDate`
- Utilisation de `@PrePersist` et `@PreUpdate`
- Mise en place d’un `UserRepository`
- Implémentation du controller `POST /register`
- Vérification des utilisateurs existants
- Encodage du mot de passe avec **BCrypt**
- Création du DTO `UserRegisterDto` pour ne retourner que `id`, `username`, `role`

### Étape 3 : Sécurité avec JWT

- Configuration complète de Spring Security :
  - Filtres personnalisés JWT (`JwtAuthenticationFilter`)
  - `AuthenticationProvider` + `AuthenticationManager`
  - `JwtTokenUtil` pour la génération et validation des tokens
- Implémentation de l’endpoint `POST /authenticate` pour recevoir un JWT
- Endpoint sécurisé `GET /me` retournant les infos de l’utilisateur connecté (`id`, `username`, `role` uniquement)

## 🔐 Endpoints disponibles

### POST `/register`

Crée un nouvel utilisateur. Exemples :

```json
{
  "username": "john",
  "password": "secret"
}
```

Réponse (201 Created) :

```json
{
  "id": 1,
  "username": "john",
  "role": "ROLE_USER"
}
```

### POST `/authenticate`

Authentifie un utilisateur et retourne un JWT.

```json
{
  "username": "john",
  "password": "secret"
}
```

Réponse (200 OK) :

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### GET `/me` (Protégé)

Nécessite un token dans le header `Authorization`.

```http
Authorization: Bearer <token>
```

Réponse (200 OK) :

```json
{
  "id": 1,
  "username": "john",
  "role": "ROLE_USER"
}
```

## ✅ Bonnes pratiques intégrées

- Mot de passe jamais retourné (annoté `@JsonIgnore`)
- DTOs utilisés pour exposer uniquement les données nécessaires
- Vérification des champs vides
- Gestion des erreurs : utilisateur existant, mauvais credentials, etc.
- Base de données auto-mise à jour à chaque lancement

## 💬 À propos

Projet réalisé dans le cadre du cursus **ETNA** – développement backend avec **Spring Boot**.  
Les étapes sont validées par le professeur au fil de l’avancement.

## ✍️ Auteur

**Luis (alias doudea_l)** \
**Jonathan (alias jory_j)**  

Projet ETNA – Étape 3