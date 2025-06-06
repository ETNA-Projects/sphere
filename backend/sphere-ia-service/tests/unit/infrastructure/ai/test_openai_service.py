import pytest
from unittest.mock import Mock, patch, MagicMock
import json
from openai import APIError, RateLimitError, Timeout
from pydantic import ValidationError

import sys

class FakeRateLimitError(Exception): pass
class FakeTimeout(Exception): pass
class FakeAPIError(Exception): pass

sys.modules['app.infrastructure.ai.openai_service'].RateLimitError = FakeRateLimitError
sys.modules['app.infrastructure.ai.openai_service'].Timeout = FakeTimeout
sys.modules['app.infrastructure.ai.openai_service'].APIError = FakeAPIError

from app.infrastructure.ai.openai_service import (
    OpenAIClient,
    OpenAIConfig,
    OpenAIError,
    ask_openai_json,
    ask_openai_raw,
    create_openai_client,
    _retry_on_error
)

@pytest.fixture
def mock_openai_client():
    """Mock du client OpenAI"""
    with patch('app.infrastructure.ai.openai_service.OpenAI') as mock:
        mock_client = MagicMock()
        mock.return_value = mock_client
        yield mock_client

@pytest.fixture
def mock_completion_response():
    """Mock d'une réponse de completion OpenAI"""
    mock_response = MagicMock()
    mock_response.choices = [MagicMock()]
    mock_response.choices[0].message.content = '{"result": "test response"}'
    mock_response.usage.total_tokens = 100
    return mock_response

@pytest.fixture
def sample_config():
    """Configuration OpenAI d'exemple"""
    return OpenAIConfig(
        model="gpt-4",
        temperature=0.7,
        max_tokens=1000,
        timeout=30,
        max_retries=2,
        retry_delay=1.0
    )

class TestOpenAIConfig:
    """Tests pour la configuration OpenAI"""
    
    def test_config_creation_with_defaults(self):
        """Test de création avec les valeurs par défaut"""
        config = OpenAIConfig()
        assert config.model is not None
        assert config.temperature >= 0
        assert config.timeout > 0
        assert config.max_retries >= 0
    
    def test_config_creation_with_custom_values(self, sample_config):
        """Test de création avec valeurs personnalisées"""
        assert sample_config.model == "gpt-4"
        assert sample_config.temperature == 0.7
        assert sample_config.max_tokens == 1000
        assert sample_config.timeout == 30
        assert sample_config.max_retries == 2

class TestOpenAIClient:
    """Tests pour le client OpenAI"""
    
    def test_client_initialization(self, mock_openai_client, sample_config):
        """Test d'initialisation du client"""
        client = OpenAIClient(config=sample_config)
        assert client.config == sample_config
        assert client._request_count == 0
        assert client._total_tokens == 0
    
    def test_clean_json_response_valid_json(self):
        """Test de nettoyage d'une réponse JSON valide"""
        client = OpenAIClient()
        response = '```json\n{"key": "value"}\n```'
        cleaned = client._clean_json_response(response)
        assert cleaned == '{"key": "value"}'
    
    def test_clean_json_response_without_markdown(self):
        """Test de nettoyage sans balises markdown"""
        client = OpenAIClient()
        response = '{"clean": "json"}'
        cleaned = client._clean_json_response(response)
        assert cleaned == '{"clean": "json"}'
    
    def test_clean_json_response_invalid_structure(self):
        """Test d'erreur avec structure JSON invalide"""
        client = OpenAIClient()
        response = 'invalid json structure'
        with pytest.raises(ValueError) as exc_info:
            client._clean_json_response(response)
        assert "Structure JSON invalide" in str(exc_info.value)
    
    def test_validate_json_structure_valid_dict(self):
        """Test de validation avec dictionnaire valide"""
        client = OpenAIClient()
        data = {"key": "value"}
        result = client._validate_json_structure(data)
        assert result == data
    
    def test_validate_json_structure_invalid_type(self):
        """Test d'erreur avec type invalide"""
        client = OpenAIClient()
        data = ["not", "a", "dict"]
        with pytest.raises(ValueError) as exc_info:
            client._validate_json_structure(data)
        assert "Réponse JSON doit être un objet" in str(exc_info.value)
    
    @patch('app.infrastructure.ai.openai_service.time.sleep')
    def test_make_completion_request_success(self, mock_sleep, mock_openai_client, mock_completion_response):
        """Test de requête réussie"""
        mock_openai_client.chat.completions.create.return_value = mock_completion_response
        
        client = OpenAIClient()
        client.client = mock_openai_client
        
        messages = [{"role": "user", "content": "test"}]
        result = client._make_completion_request(messages)
        
        assert result == '{"result": "test response"}'
        mock_openai_client.chat.completions.create.assert_called_once()
    
    @patch('app.infrastructure.ai.openai_service._retry_on_error')
    def test_make_completion_request_empty_response(self, mock_retry_decorator, mock_openai_client):
        """Test d'erreur avec réponse vide"""
        # Le décorateur ne doit pas interférer avec ce test
        mock_retry_decorator.return_value = lambda f: f
        
        mock_response = MagicMock()
        mock_response.choices = [MagicMock()]
        mock_response.choices[0].message.content = None
        mock_response.usage = None
        mock_openai_client.chat.completions.create.return_value = mock_response
        
        client = OpenAIClient()
        client.client = mock_openai_client
        
        messages = [{"role": "user", "content": "test"}]
        with pytest.raises(OpenAIError) as exc_info:
            client._make_completion_request(messages)
        assert "Réponse vide reçue d'OpenAI" in str(exc_info.value)
    
    def test_ask_json_success(self, mock_openai_client):
        """Test de demande JSON réussie"""
        mock_response = MagicMock()
        mock_response.choices = [MagicMock()]
        mock_response.choices[0].message.content = '{"success": true}'
        mock_response.usage.total_tokens = 50
        mock_openai_client.chat.completions.create.return_value = mock_response
        
        client = OpenAIClient()
        client.client = mock_openai_client
        
        result = client.ask_json("test prompt")
        
        assert result == {"success": True}
        mock_openai_client.chat.completions.create.assert_called_once()
    
    def test_ask_json_with_system_message(self, mock_openai_client):
        """Test de demande JSON avec message système"""
        mock_response = MagicMock()
        mock_response.choices = [MagicMock()]
        mock_response.choices[0].message.content = '{"test": "response"}'
        mock_response.usage.total_tokens = 30
        mock_openai_client.chat.completions.create.return_value = mock_response
        
        client = OpenAIClient()
        client.client = mock_openai_client
        
        result = client.ask_json("prompt", system_message="Custom system message")
        
        assert result == {"test": "response"}
        # Vérifier que le message système personnalisé a été utilisé
        call_args = mock_openai_client.chat.completions.create.call_args
        messages = call_args[1]['messages']
        assert messages[0]['content'] == "Custom system message"
    
    @patch('app.infrastructure.ai.openai_service._retry_on_error')
    def test_ask_json_invalid_json_response(self, mock_retry_decorator, mock_openai_client):
        # Le décorateur ne doit pas interférer avec ce test
        mock_retry_decorator.return_value = lambda f: f

        mock_response = MagicMock()
        mock_response.choices = [MagicMock()]
        mock_response.choices[0].message.content = 'invalid json'
        mock_response.usage = MagicMock()
        mock_response.usage.total_tokens = 20
        mock_openai_client.chat.completions.create.return_value = mock_response

        client = OpenAIClient()
        client.client = mock_openai_client

        with pytest.raises(OpenAIError) as exc_info:
            client.ask_json("test prompt")
        assert "Structure JSON invalide" in str(exc_info.value)
    
    def test_ask_raw_success(self, mock_openai_client):
        """Test de demande texte brute réussie"""
        mock_response = MagicMock()
        mock_response.choices = [MagicMock()]
        mock_response.choices[0].message.content = "Raw text response"
        mock_response.usage.total_tokens = 40
        mock_openai_client.chat.completions.create.return_value = mock_response
        
        client = OpenAIClient()
        client.client = mock_openai_client
        
        result = client.ask_raw("test prompt")
        
        assert result == "Raw text response"
        mock_openai_client.chat.completions.create.assert_called_once()
    
    def test_ask_conversation_success(self, mock_openai_client):
        """Test de conversation multi-tours"""
        mock_response = MagicMock()
        mock_response.choices = [MagicMock()]
        mock_response.choices[0].message.content = "Conversation response"
        mock_response.usage.total_tokens = 60
        mock_openai_client.chat.completions.create.return_value = mock_response
        
        client = OpenAIClient()
        client.client = mock_openai_client
        
        messages = [
            {"role": "user", "content": "Hello"},
            {"role": "assistant", "content": "Hi there!"},
            {"role": "user", "content": "How are you?"}
        ]
        
        result = client.ask_conversation(messages)
        
        assert result == "Conversation response"
        mock_openai_client.chat.completions.create.assert_called_once()
    
    def test_get_metrics(self, mock_openai_client):
        """Test de récupération des métriques"""
        client = OpenAIClient()
        client._request_count = 5
        client._total_tokens = 250
        
        metrics = client.get_metrics()
        
        assert metrics["total_requests"] == 5
        assert metrics["total_tokens"] == 250
        assert metrics["average_tokens_per_request"] == 50

class TestRetryDecorator:
    """Tests pour le décorateur de retry"""

    @patch("time.sleep")
    @patch("app.infrastructure.ai.openai_service.RateLimitError", new=Exception)
    def test_retry_on_rate_limit_error(mock_rate_limit, mock_sleep):
        call_count = {"n": 0}
        from app.infrastructure.ai.openai_service import _retry_on_error

        @_retry_on_error(max_retries=2, retry_delay=0.1)
        def failing_function():
            call_count["n"] += 1
            if call_count["n"] < 3:
                raise Exception("Rate limit exceeded")
            return "success"
        
        result = failing_function()
        assert result == "success"
        assert mock_sleep.call_count == 2  # Deux retries avant succès
    
    @patch("app.infrastructure.ai.openai_service.APIError", new=Exception)
    def test_retry_api_error_not_retried(self):
        from app.infrastructure.ai.openai_service import _retry_on_error, OpenAIError

        @_retry_on_error(max_retries=2)
        def failing_function():
            raise Exception("API Error")
        
        with pytest.raises(OpenAIError) as exc_info:
            failing_function()
        assert "Erreur API OpenAI" in str(exc_info.value)

class TestGlobalFunctions:
    """Tests pour les fonctions globales"""
    
    @patch('app.infrastructure.ai.openai_service._default_client')
    def test_ask_openai_json(self, mock_client):
        """Test de la fonction globale ask_openai_json"""
        mock_client.ask_json.return_value = {"global": "test"}
        
        result = ask_openai_json("test prompt")
        
        assert result == {"global": "test"}
        mock_client.ask_json.assert_called_once_with("test prompt")
    
    @patch('app.infrastructure.ai.openai_service._default_client')
    def test_ask_openai_raw(self, mock_client):
        """Test de la fonction globale ask_openai_raw"""
        mock_client.ask_raw.return_value = "global raw response"
        
        result = ask_openai_raw("test prompt")
        
        assert result == "global raw response"
        mock_client.ask_raw.assert_called_once_with("test prompt")
    
    def test_create_openai_client(self):
        """Test de création de client personnalisé"""
        client = create_openai_client(model="gpt-3.5-turbo", temperature=0.5, max_retries=1)
        
        assert client.config.model == "gpt-3.5-turbo"
        assert client.config.temperature == 0.5
        assert client.config.max_retries == 1
