#!/bin/bash

# Script pour créer la structure complète des tests
# Usage: ./create_test_structure.sh

set -e  # Arrête le script en cas d'erreur

# Couleurs pour les messages
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${BLUE}🧪 Création de la structure complète des tests pour Sphere IA${NC}"
echo -e "${YELLOW}📅 $(date)${NC}"
echo ""

# Vérification qu'on est dans le bon répertoire
if [ ! -d "app" ]; then
    echo -e "${RED}❌ Erreur: Le dossier 'app' n'existe pas. Êtes-vous dans le bon répertoire ?${NC}"
    exit 1
fi

# Création du dossier tests principal
echo -e "${GREEN}📁 Création du dossier tests principal...${NC}"
mkdir -p tests

# Structure des tests à créer
declare -a test_structure=(
    # Configuration et setup
    "tests/__init__.py"
    "tests/conftest.py"
    "tests/fixtures"
    "tests/fixtures/__init__.py"
    "tests/fixtures/exercise_fixtures.py"
    "tests/fixtures/quiz_fixtures.py"
    "tests/fixtures/resume_fixtures.py"
    "tests/fixtures/pdf_fixtures.py"
    "tests/fixtures/openai_fixtures.py"
    
    # Tests unitaires
    "tests/unit"
    "tests/unit/__init__.py"
    
    # Tests domain (logique métier)
    "tests/unit/domain"
    "tests/unit/domain/__init__.py"
    "tests/unit/domain/exercise"
    "tests/unit/domain/exercise/__init__.py"
    "tests/unit/domain/exercise/test_entities.py"
    "tests/unit/domain/exercise/test_usecases.py"
    "tests/unit/domain/quiz"
    "tests/unit/domain/quiz/__init__.py"
    "tests/unit/domain/quiz/test_entities.py"
    "tests/unit/domain/quiz/test_usecases.py"
    "tests/unit/domain/resume"
    "tests/unit/domain/resume/__init__.py"
    "tests/unit/domain/resume/test_entities.py"
    "tests/unit/domain/resume/test_usecases.py"
    
    # Tests infrastructure
    "tests/unit/infrastructure"
    "tests/unit/infrastructure/__init__.py"
    "tests/unit/infrastructure/ai"
    "tests/unit/infrastructure/ai/__init__.py"
    "tests/unit/infrastructure/ai/test_openai_service.py"
    "tests/unit/infrastructure/file"
    "tests/unit/infrastructure/file/__init__.py"
    "tests/unit/infrastructure/file/test_file_service.py"
    "tests/unit/infrastructure/pdf"
    "tests/unit/infrastructure/pdf/__init__.py"
    "tests/unit/infrastructure/pdf/test_pdf_service.py"
    "tests/unit/infrastructure/pdf/generator"
    "tests/unit/infrastructure/pdf/generator/__init__.py"
    "tests/unit/infrastructure/pdf/generator/test_base_generator_pdf.py"
    "tests/unit/infrastructure/pdf/generator/test_exercises_generator_pdf.py"
    "tests/unit/infrastructure/pdf/generator/test_utils.py"
    
    # Tests controllers
    "tests/unit/controllers"
    "tests/unit/controllers/__init__.py"
    "tests/unit/controllers/test_exercise_controller.py"
    "tests/unit/controllers/test_quiz_controller.py"
    "tests/unit/controllers/test_resume_controller.py"
    
    # Tests mappers
    "tests/unit/mappers"
    "tests/unit/mappers/__init__.py"
    "tests/unit/mappers/test_exercise_mapper.py"
    "tests/unit/mappers/test_quiz_mapper.py"
    "tests/unit/mappers/test_resume_mapper.py"
    
    # Tests prompts
    "tests/unit/prompts"
    "tests/unit/prompts/__init__.py"
    "tests/unit/prompts/test_base.py"
    "tests/unit/prompts/exercise"
    "tests/unit/prompts/exercise/__init__.py"
    "tests/unit/prompts/exercise/test_generate.py"
    "tests/unit/prompts/quiz"
    "tests/unit/prompts/quiz/__init__.py"
    "tests/unit/prompts/quiz/test_generate.py"
    "tests/unit/prompts/resume"
    "tests/unit/prompts/resume/__init__.py"
    "tests/unit/prompts/resume/test_generate.py"
    
    # Tests schemas
    "tests/unit/schemas"
    "tests/unit/schemas/__init__.py"
    "tests/unit/schemas/test_exercise.py"
    "tests/unit/schemas/test_quiz.py"
    "tests/unit/schemas/test_resume.py"
    
    # Tests utils
    "tests/unit/utils"
    "tests/unit/utils/__init__.py"
    "tests/unit/utils/test_constants.py"
    "tests/unit/utils/test_pdf_reader.py"
    
    # Tests d'intégration
    "tests/integration"
    "tests/integration/__init__.py"
    "tests/integration/api"
    "tests/integration/api/__init__.py"
    "tests/integration/api/v1"
    "tests/integration/api/v1/__init__.py"
    "tests/integration/api/v1/endpoints"
    "tests/integration/api/v1/endpoints/__init__.py"
    "tests/integration/api/v1/endpoints/test_exercise.py"
    "tests/integration/api/v1/endpoints/test_quiz.py"
    "tests/integration/api/v1/endpoints/test_resume.py"
    
    # Tests workflow (end-to-end)
    "tests/integration/workflows"
    "tests/integration/workflows/__init__.py"
    "tests/integration/workflows/test_exercise_generation_workflow.py"
    "tests/integration/workflows/test_quiz_generation_workflow.py"
    "tests/integration/workflows/test_resume_generation_workflow.py"
    "tests/integration/workflows/test_pdf_generation_workflow.py"
    
    # Tests end-to-end
    "tests/e2e"
    "tests/e2e/__init__.py"
    "tests/e2e/test_full_exercise_flow.py"
    "tests/e2e/test_full_quiz_flow.py"
    "tests/e2e/test_full_resume_flow.py"
    
    # Tests de performance
    "tests/performance"
    "tests/performance/__init__.py"
    "tests/performance/test_openai_performance.py"
    "tests/performance/test_pdf_generation_performance.py"
    "tests/performance/test_api_load_testing.py"
    
    # Tests de sécurité
    "tests/security"
    "tests/security/__init__.py"
    "tests/security/test_api_security.py"
    "tests/security/test_input_validation.py"
    
    # Tests de compatibilité
    "tests/compatibility"
    "tests/compatibility/__init__.py"
    "tests/compatibility/test_pdf_compatibility.py"
    "tests/compatibility/test_unicode_support.py"
    
    # Configuration et helpers
    "tests/helpers"
    "tests/helpers/__init__.py"
    "tests/helpers/mock_openai.py"
    "tests/helpers/pdf_test_utils.py"
    "tests/helpers/api_test_client.py"
    "tests/helpers/data_generators.py"
    
    # Configuration pytest
    "tests/pytest.ini"
    "tests/.coveragerc"
    "tests/test_requirements.txt"
)

echo -e "${GREEN}📁 Création de la structure des dossiers et fichiers...${NC}"

# Création des dossiers et fichiers
for item in "${test_structure[@]}"; do
    if [[ "$item" == *".py" ]] || [[ "$item" == *".ini" ]] || [[ "$item" == *".txt" ]] || [[ "$item" == *".coveragerc" ]]; then
        # C'est un fichier
        dir=$(dirname "$item")
        mkdir -p "$dir"
        
        if [ ! -f "$item" ]; then
            touch "$item"
            echo -e "  ${BLUE}📄 Créé:${NC} $item"
        else
            echo -e "  ${YELLOW}⚠️  Existe déjà:${NC} $item"
        fi
    else
        # C'est un dossier
        if [ ! -d "$item" ]; then
            mkdir -p "$item"
            echo -e "  ${GREEN}📁 Créé:${NC} $item"
        else
            echo -e "  ${YELLOW}⚠️  Existe déjà:${NC} $item"
        fi
    fi
done

echo ""
echo -e "${GREEN}✅ Structure des tests créée avec succès !${NC}"
echo ""

# Création du fichier principal de configuration pytest
echo -e "${BLUE}⚙️  Création des fichiers de configuration...${NC}"

# pytest.ini
cat > tests/pytest.ini << 'EOF'
[tool:pytest]
testpaths = .
python_files = test_*.py
python_functions = test_*
python_classes = Test*
addopts = 
    -v
    --tb=short
    --strict-markers
    --strict-config
    --cov=app
    --cov-report=html
    --cov-report=term-missing
    --cov-fail-under=80
    --durations=10
markers =
    unit: marks tests as unit tests
    integration: marks tests as integration tests
    e2e: marks tests as end-to-end tests
    performance: marks tests as performance tests
    security: marks tests as security tests
    slow: marks tests as slow running
    openai: marks tests that use OpenAI API
    pdf: marks tests that generate PDFs
    requires_fonts: marks tests that require font files
filterwarnings =
    ignore::DeprecationWarning
    ignore::PendingDeprecationWarning
EOF

# .coveragerc
cat > tests/.coveragerc << 'EOF'
[run]
source = app
omit = 
    */tests/*
    */venv/*
    */__pycache__/*
    */migrations/*
    app/jobs/*
    */conftest.py

[report]
exclude_lines =
    pragma: no cover
    def __repr__
    raise AssertionError
    raise NotImplementedError
    if __name__ == .__main__.:
    if TYPE_CHECKING:

[html]
directory = tests/htmlcov
EOF

# test_requirements.txt
cat > tests/test_requirements.txt << 'EOF'
# Tests core
pytest>=7.4.0
pytest-asyncio>=0.21.0
pytest-cov>=4.1.0
pytest-mock>=3.11.0
pytest-xdist>=3.3.0

# HTTP testing
httpx>=0.24.0
pytest-httpx>=0.21.0

# Performance testing
pytest-benchmark>=4.0.0
locust>=2.15.0

# Test data generation
factory-boy>=3.3.0
faker>=19.0.0

# Mocking
responses>=0.23.0
freezegun>=1.2.0

# FastAPI testing
fastapi[all]>=0.100.0

# PDF testing
PyPDF2>=3.0.0

# Utilities
pytest-sugar>=0.9.7
pytest-clarity>=1.0.1
pytest-html>=3.2.0
EOF

# conftest.py principal
cat > tests/conftest.py << 'EOF'
"""
Configuration globale pour les tests Sphere IA
"""
import pytest
import asyncio
from typing import Generator, AsyncGenerator
from unittest.mock import Mock, patch
from fastapi.testclient import TestClient
import tempfile
import os
from pathlib import Path

# Import de l'application
import sys
sys.path.append(str(Path(__file__).parent.parent))

from app.config.settings import settings
from main import app

# Configuration des fixtures globales
@pytest.fixture(scope="session")
def event_loop():
    """Créé un event loop pour toute la session de tests"""
    loop = asyncio.get_event_loop_policy().new_event_loop()
    yield loop
    loop.close()

@pytest.fixture
def test_client() -> Generator[TestClient, None, None]:
    """Client de test FastAPI"""
    with TestClient(app) as client:
        yield client

@pytest.fixture
def mock_openai_client():
    """Mock du client OpenAI"""
    with patch("app.infrastructure.ai.openai_service.OpenAI") as mock:
        yield mock

@pytest.fixture
def temp_pdf_dir():
    """Dossier temporaire pour les tests PDF"""
    with tempfile.TemporaryDirectory() as temp_dir:
        yield temp_dir

@pytest.fixture
def sample_fonts_dir():
    """Dossier avec les fonts de test"""
    fonts_dir = Path(__file__).parent.parent / "fonts"
    if fonts_dir.exists():
        yield str(fonts_dir)
    else:
        # Créer un dossier temporaire avec des fonts mock
        with tempfile.TemporaryDirectory() as temp_dir:
            yield temp_dir

@pytest.fixture(autouse=True)
def setup_test_environment():
    """Configuration automatique pour chaque test"""
    # Sauvegarde des variables d'environnement
    original_env = os.environ.copy()
    
    # Configuration pour les tests
    os.environ["TESTING"] = "true"
    os.environ["OPENAI_API_KEY"] = "test_key_fake"
    
    yield
    
    # Restauration
    os.environ.clear()
    os.environ.update(original_env)

@pytest.fixture
def disable_openai_calls():
    """Désactive complètement les appels OpenAI pour les tests"""
    with patch("app.infrastructure.ai.openai_service.client") as mock_client:
        mock_response = Mock()
        mock_response.choices = [Mock()]
        mock_response.choices[0].message.content = '{"test": "response"}'
        mock_client.chat.completions.create.return_value = mock_response
        yield mock_client

# Marqueurs personnalisés
def pytest_configure(config):
    """Configuration des marqueurs personnalisés"""
    config.addinivalue_line("markers", "unit: Unit tests")
    config.addinivalue_line("markers", "integration: Integration tests")
    config.addinivalue_line("markers", "e2e: End-to-end tests")
    config.addinivalue_line("markers", "performance: Performance tests")
    config.addinivalue_line("markers", "security: Security tests")
    config.addinivalue_line("markers", "slow: Slow running tests")
    config.addinivalue_line("markers", "openai: Tests using OpenAI API")
    config.addinivalue_line("markers", "pdf: Tests generating PDFs")
    config.addinivalue_line("markers", "requires_fonts: Tests requiring font files")
EOF

echo -e "${GREEN}✅ Fichiers de configuration créés !${NC}"
echo ""

# Affichage du résumé
echo -e "${BLUE}📊 Résumé de la structure créée:${NC}"
echo ""
echo -e "${GREEN}🧪 Tests unitaires:${NC} $(find tests/unit -name "*.py" 2>/dev/null | wc -l | tr -d ' ') fichiers"
echo -e "${GREEN}🔗 Tests d'intégration:${NC} $(find tests/integration -name "*.py" 2>/dev/null | wc -l | tr -d ' ') fichiers"
echo -e "${GREEN}🎯 Tests end-to-end:${NC} $(find tests/e2e -name "*.py" 2>/dev/null | wc -l | tr -d ' ') fichiers"
echo -e "${GREEN}⚡ Tests de performance:${NC} $(find tests/performance -name "*.py" 2>/dev/null | wc -l | tr -d ' ') fichiers"
echo -e "${GREEN}🔒 Tests de sécurité:${NC} $(find tests/security -name "*.py" 2>/dev/null