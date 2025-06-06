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
