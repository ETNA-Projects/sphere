# 🧠 Sphere AI Microservice

Microservice d’intelligence artificielle basé sur **FastAPI** qui utilise **OpenAI** pour générer :

- des **résumés** de documents
- des **quiz**
- des **exercices**
- et des **exports PDF** personnalisés

---

## 🚀 Fonctionnalités

- 🔍 Résumé automatique de texte
- ❓ Génération de quiz à choix multiples
- 📝 Génération d'exercices type rédaction
- 📄 Export au format PDF
- 🧠 Utilise OpenAI (GPT) pour la génération de contenu

---

## ⚙️ Technologies utilisées

- **Python 3.11+**
- **FastAPI** pour l’API REST
- **OpenAI Python SDK**
- **ReportLab / FPDF** pour la génération PDF
- **python-dotenv** pour la configuration via `.env`

---

## 📁 Structure du projet
```
sphere-ai-service/
├── main.py                         # Point d’entrée de l'application FastAPI
├── requirements.txt                # Dépendances de production
├── requirements-dev.txt            # Dépendances de développement
├── .env                            # Configuration sensible (non versionné)
├── commands.txt                    # Script de test ou commandes
├── app/
│ ├── api/                          # Routing FastAPI
│ │ ├── v1/endpoints/               # Endpoints (resume, quiz, exercise)
│ │ └── v1/router.py                # Regroupe les routes
│ ├── controllers/                  # Logique d’application
│ ├── domain/                       # Usecases + Entités métier
│ ├── infrastructure/               # Services (OpenAI, PDF, fichiers)
│ ├── prompts/                      # Prompts utilisés pour LLM
│ ├── schemas/                      # Schémas de validation Pydantic
│ ├── utils/                        # Outils annexes (lecteur PDF, etc.)
│ └── config/settings.py            # Chargement de la configuration
├── fonts/                          # Polices utilisées pour PDF
└── .gitignore                      # Fichiers exclus du versioning
```


## 🛠️ Installation & Lancement

### 1 Installer les dépendances

```
pip install -r requirements.txt
```

### 2 Ajouter un fichier .env

OPENAI_API_KEY= {votre token}

### 3 Lancer l'application FastAPI
Le service sera disponible sur :
📍 http://localhost:8000

Documentation Swagger :
📚 http://localhost:8000/docs

## 📡 API Endpoints
Méthode	Endpoint	Description
- POST	/v1/resume	Génère un résumé
- POST	/v1/quiz	Génère un quiz à choix multiples
- POST	/v1/exercise	Génère des exercices rédactionnels