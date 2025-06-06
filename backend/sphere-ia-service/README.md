
# 📚 Sphere IA Service

> Service IA dédié à la génération d'exercices, de quiz, de résumés et de documents pédagogiques au sein de la plateforme Sphere.

## 🎯 Objectif

Le service `sphere-ia-service` est une micro-app dédiée au traitement pédagogique via intelligence artificielle. Il permet de :

- Générer automatiquement des **quiz** adaptés à un contenu donné
- Proposer des **exercices pédagogiques** personnalisés
- Générer des **résumés** efficaces à partir de documents longs
- Produire des **PDFs lisibles et structurés**
- Centraliser les appels à **OpenAI** avec gestion des erreurs, du logging, des métriques et du backoff

---

## ⚙️ Stack Technique

- **Python 3.11+**
- **FastAPI** — API REST asynchrone
- **Pydantic** — Validation stricte des données
- **OpenAI SDK** — Génération IA (GPT-4o)
- **PyPDF2, ReportLab** — Génération et traitement de PDF
- **pytest** — Tests unitaires, intégration, E2E, perf et sécurité
- **Uvicorn** — Serveur ASGI

---

## 🧠 Fonctionnalités principales

| Fonction | Description |
|---------|-------------|
| `generate_quiz_from_text` | Génère des quiz multi-choix à partir de contenu |
| `generate_exercises_from_text` | Génère des exercices pédagogiques |
| `generate_resume_from_text` | Résume du texte (FR/EN) |
| `create_pdf_from_exercises` | Produit un fichier PDF à partir d'exercices |
| `ask_openai_json` | Wrapper pour OpenAI avec réponse JSON attendue |
| `ask_openai_raw` | Wrapper pour réponse libre textuelle |
| `OpenAIClient` | Classe intelligente avec retries, logs et backoff |

---

## 🧪 Lancer les tests

```bash
# Installer les dépendances de test
pip install -r requirements-dev.txt

# Exécuter tous les tests
pytest

# Avec couverture
pytest --cov=app --cov-report=term-missing --cov-report=html
```

🔍 Le rapport HTML sera généré dans `tests/htmlcov/index.html`. 

## 📁 Structure des dossiers

| Dossier | Description |
|---------|-------------|
| `app/api/` | Routes FastAPI |
| `app/controllers/` | Logique métier intermédiaire |
| `app/domain/` | Entités + Usecases |
| `app/infrastructure/` | OpenAI, PDF, fichiers |
| `app/mappers/` | Transformateurs Schema ↔ Entities |
| `app/prompts/` | Prompts organisés |
| `app/schemas/` | Schémas Pydantic |
| `app/utils/` | Outils PDF et constantes |
| `tests/unit/` | Tests unitaires |
| `tests/integration/` | Tests API et Workflows |
| `tests/e2e/` | Tests de bout-en-bout |
| `tests/performance/` | Benchmarks |
| `tests/security/` | Sécurité et validation |
| `tests/compatibility/` | Compatibilité (PDF, Unicode) |

## ✨ Contributions et bonnes pratiques

- Code documenté et typé avec mypy
- Respect de la séparation Controller / Usecase / Domain
- Prompts stockés dans `app/prompts` par usage
- Tests exhaustifs pour tous les composants
- Configuration `pytest.ini` avec catégories de tests

## 🚀 Lancer l’API en local

```bash
uvicorn main:app --reload
```

## Auteurs

- Luis, développeur, architecte et chef de projet Sphere
- Jonathan, développeur Sphere

## 🗂️ Licence propriétaire – Sphere

Le code source, la documentation et tous les fichiers contenus dans ce dépôt sont la propriété exclusive de l’équipe de développement de Sphere.

🔒 Tous droits réservés.

Aucune partie de ce projet ne peut être :
- copiée,
- modifiée,
- distribuée,
- utilisée dans un projet personnel, commercial ou open source,
- ni intégrée à un autre produit,

sans l'autorisation écrite préalable et expresse de l'auteur principal.

Tout usage non autorisé est strictement interdit et pourra faire l'objet de poursuites judiciaires conformément aux lois en vigueur sur la propriété intellectuelle.

© 2025 Sphere IA – Tous droits réservés.


