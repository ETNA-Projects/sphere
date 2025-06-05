# Sphere Storage Service

Service de gestion de stockage de fichiers utilisant MinIO (compatible S3), développé en Go avec le framework Gin.

## 🚀 Fonctionnalités principales

 - **Upload** de fichiers avec renommage sécurisé (timestamp)

 - **Listing** des fichiers présents dans le bucket MinIO

 - **Génération** de liens de téléchargement temporaires (presigned URLs)

 - **Configuration** via variables d’environnement (.env)

## ⚙️ Technologies

  - **Go 1.20+**

  - **Gin** (framework HTTP)

  - **MinIO Go SDK** (stockage compatible S3)

  - **dotenv** (gestion des variables d’environnement)

## 📁 Structure du projet

```
sphere-storage-service/
├── cmd/
│   └── server/
│       └── main.go             # Point d’entrée du service
├── config/
│   └── config.go               # Chargement de la configuration
├── internal/
│   ├── handlers/
│   │   └── file_handler.go     # Handlers HTTP (upload, liste, download)
│   └── storage/
│       └── minio.go            # Initialisation et interactions MinIO
├── .env                       # Variables d’environnement (non versionné)
├── go.mod
├── go.sum
└── README.md
```

## ⚙️ Installation & Lancement
### 1. Prérequis

- **Go 1.20+** installé

-  **MinIO** serveur en fonctionnement

- **Variables d’environnement** configurées dans .env :
```
    MINIO_ENDPOINT=localhost:9000
    MINIO_ACCESS_KEY=minioadmin
    MINIO_SECRET_KEY=minioadmin
    MINIO_USE_SSL=false
    MINIO_BUCKET_NAME=uploads
```

### 2. Lancement du serveur MinIO (exemple)
```
minio server /chemin/vers/dossier --console-address :9001
```
### 3. Lancement du service Storage
```
go run ./cmd/server
```
Le service sera accessible sur http://localhost:8080

#### 🎯 API Endpoints
Méthode	Endpoint	Description
POST	/upload	Upload d’un fichier
GET	/files	Liste des fichiers dans le bucket
GET	/download/:filename	Génère un lien presigned pour télécharger un fichier
#### 🎯 Guide d’utilisation
 - **Upload d’un fichier :**

curl -X POST http://localhost:8080/upload -F "file=@./monfichier.pdf"

Réponse exemple :

{
  "filename": "1685998906_monfichier.pdf",
  "message": "Fichier uploadé avec succès"
}

 - **Lister les fichiers :**

curl http://localhost:8080/files

 - **Télécharger un fichier**

Récupérer un lien de téléchargement presigné :

curl http://localhost:8080/download/1685998906_monfichier.pdf

Réponse :

{
  "url": "http://localhost:9000/uploads/1685998906_monfichier.pdf?X-Amz-Algorithm=AWS4-HMAC-SHA256&..."
}

Puis télécharger le fichier en utilisant l’URL fournie.

## ✍️ Auteurs

**Luis DOUDEAU** & **Jonathan JORY**  
Projet ETNA – Développement d'API REST avec Spring Boot et Frontend React/Next.js

---

*Application développée dans le cadre du cursus ETNA pour l'apprentissage des technologies web modernes.*


