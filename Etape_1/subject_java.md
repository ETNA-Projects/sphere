# IDV-WEB4 / API REST / Étape 1 (Java)

## Module

| Modalités       | Type                                                                                      |
|------------------|-------------------------------------------------------------------------------------------|
| Dépôt            | [Lien vers le dépôt](https://rendu-git.etna-alternance.net/module-9981/activity-53345/group-1055182) |
| Dossier          | `Etape_1/`                                                                                |
| Correction       | Moulinette                                                                                |
| Durée            | 1 semaine                                                                                 |
| Taille de groupe | Groupe de 2                                                                               |

## Objectifs

| Notion     | Description                             |
|------------|-----------------------------------------|
| SpringBoot | Initialiser un projet avec Spring Boot  |

## Consignes

### 1. Création du projet Spring Boot avec Maven

Dans le dossier `Etape_1/`, vous devez créer un nouveau projet **Maven** via Spring Tool Suite, en utilisant **Spring Starter Project**, avec les paramètres suivants :

- **Dossier** : `quest_web_java`
- **Name** : `quest_web_java`
- **Group** : `com.quest`
- **Artifact** : `quest_web`
- **Package** : `com.quest.etna`
- **Version** : `0.0.1-SNAPSHOT`
- **Java Version** : `17` ou `21` (LTS uniquement)
- **Spring Boot Version** : `3.3.*` ou `3.4.*` (versions stables / GA uniquement)
- **Modules à ajouter** :
  - `spring-boot-starter-web`
  - `spring-boot-starter-validation`

💡 Vous pouvez aussi générer la base du projet sur [start.spring.io](https://start.spring.io/).

Lancez le projet via la classe `QuestWebJavaApplication`.  
Si tout est correctement configuré, vous verrez une **Whitelabel Error Page** à l'adresse [http://localhost:8080/](http://localhost:8080/).

---

### 2. Changement du port de l'application

Dans les propriétés de configuration du projet, changez le port par défaut `8080` pour `8090`.

---

### 3. Ajout d'un controller

Créez un package `com.quest.etna.controller`.  
Dans ce package, ajoutez une classe `DefaultController` contenant **trois méthodes** :

- `testSuccess()`  
  - URL : `/testSuccess`  
  - Code HTTP : `200`  
  - Réponse : `success`

- `testNotFound()`  
  - URL : `/testNotFound`  
  - Code HTTP : `404`  
  - Réponse : `not found`

- `testError()`  
  - URL : `/testError`  
  - Code HTTP : `500`  
  - Réponse : `error`

---

## ⚠️ Attention

> Vos appels doivent impérativement **retourner le bon contenu** _et_ **le bon code HTTP**.  
> Sinon, **l’étape sera directement refusée**.
