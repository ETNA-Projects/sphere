from openai import OpenAI, APIError, RateLimitError, Timeout
from app.config.settings import settings
import json
import re
import logging
from typing import Dict, Any, Optional, List
from dataclasses import dataclass
from functools import wraps
import time
from contextlib import contextmanager
from app.utils.constants import OPENAI_4O_MODEL, OPENAI_TEMPERATURE, OPENAI_TIMEOUT, OPENAI_MAX_RETRIES, OPENAI_RETRY_DELAY

logger = logging.getLogger(__name__)

@dataclass
class OpenAIConfig:
    """Configuration pour les appels OpenAI"""
    model: str = OPENAI_4O_MODEL
    temperature: float = OPENAI_TEMPERATURE
    max_tokens: Optional[int] = None
    timeout: int = OPENAI_TIMEOUT
    max_retries: int = OPENAI_MAX_RETRIES
    retry_delay: float = OPENAI_RETRY_DELAY

class OpenAIError(Exception):
    """Exception personnalisée pour les erreurs OpenAI"""
    pass

def _retry_on_error(max_retries: int = OPENAI_MAX_RETRIES, retry_delay: float = OPENAI_RETRY_DELAY):
    """Décorateur pour retry automatique avec backoff exponentiel"""
    def decorator(func):
        @wraps(func)
        def wrapper(*args, **kwargs):
            last_exception = None
            
            for attempt in range(max_retries + 1):
                try:
                    return func(*args, **kwargs)
                    
                except (RateLimitError, Timeout) as e:
                    last_exception = e
                    if attempt < max_retries:
                        delay = retry_delay * (2 ** attempt)  # Backoff exponentiel
                        logger.warning(f"⚠️ Tentative {attempt + 1}/{max_retries + 1} échouée : {e}")
                        logger.info(f"🔄 Retry dans {delay:.1f}s...")
                        time.sleep(delay)
                    else:
                        logger.error(f"❌ Toutes les tentatives échouées")
                        
                except APIError as e:
                    # Erreurs API non retryables
                    logger.error(f"❌ Erreur API OpenAI : {e}")
                    raise OpenAIError(f"Erreur API OpenAI : {e}") from e
            
            # Si on arrive ici, toutes les tentatives ont échoué
            raise OpenAIError(f"Échec après {max_retries + 1} tentatives : {last_exception}") from last_exception
        
        return wrapper
    return decorator

class OpenAIClient:
    """Client OpenAI optimisé avec retry, logging et validation"""
    
    def __init__(self, api_key: Optional[str] = None, config: Optional[OpenAIConfig] = None):
        self.client = OpenAI(api_key=api_key or settings.OPENAI_API_KEY)
        self.config = config or OpenAIConfig()
        self._request_count = 0
        self._total_tokens = 0
        
    @contextmanager
    def _performance_monitor(self, operation: str):
        """Monitor des performances avec métriques"""
        start_time = time.time()
        self._request_count += 1
        
        try:
            logger.info(f"🤖 OpenAI {operation} - Requête #{self._request_count}")
            yield
            
        finally:
            duration = time.time() - start_time
            logger.info(f"✅ {operation} terminé en {duration:.2f}s")
    
    def _clean_json_response(self, response: str) -> str:
        """Nettoyage robuste des réponses JSON"""
        # Suppression des blocs markdown
        cleaned = re.sub(r"^```(?:json)?\s*|\s*```$", "", response.strip(), flags=re.IGNORECASE | re.MULTILINE)
        
        # Suppression des commentaires JSON non standards
        cleaned = re.sub(r"//.*$", "", cleaned, flags=re.MULTILINE)
        
        # Suppression des espaces en trop
        cleaned = cleaned.strip()
        
        # Validation basique de la structure JSON
        if not (cleaned.startswith('{') and cleaned.endswith('}')):
            if not (cleaned.startswith('[') and cleaned.endswith(']')):
                raise ValueError(f"Structure JSON invalide : doit commencer par {{ ou [ et finir par }} ou ]")
        
        return cleaned
    
    def _validate_json_structure(self, data: Any) -> Dict[str, Any]:
        """Validation de la structure JSON retournée"""
        if not isinstance(data, dict):
            raise ValueError(f"Réponse JSON doit être un objet, reçu : {type(data).__name__}")
        
        return data
    
    @_retry_on_error()
    def _make_completion_request(self, messages: List[Dict[str, str]], **kwargs) -> str:
        """Requête OpenAI avec gestion d'erreur robuste"""
        completion_params = {
            "model": self.config.model,
            "messages": messages,
            "temperature": self.config.temperature,
            "timeout": self.config.timeout,
            **kwargs
        }
        
        # Ajout conditionnel de max_tokens
        if self.config.max_tokens:
            completion_params["max_tokens"] = self.config.max_tokens
        
        logger.debug(f"📤 Requête OpenAI : {completion_params['model']} - {len(messages)} messages")
        
        response = self.client.chat.completions.create(**completion_params)
        
        # Métriques de suivi
        if hasattr(response, 'usage') and response.usage:
            self._total_tokens += response.usage.total_tokens
            logger.debug(f"📊 Tokens utilisés : {response.usage.total_tokens} (Total session : {self._total_tokens})")
        
        content = response.choices[0].message.content
        if not content:
            raise OpenAIError("Réponse vide reçue d'OpenAI")
        
        return content.strip()
    
    def ask_json(self, prompt: str, system_message: str = None, **kwargs) -> Dict[str, Any]:
        """
        Demande une réponse JSON structurée à OpenAI
        
        Args:
            prompt: Le prompt utilisateur
            system_message: Message système optionnel (défaut : assistant pédagogique)
            **kwargs: Paramètres supplémentaires pour l'API OpenAI
            
        Returns:
            Dict contenant la réponse JSON parsée
            
        Raises:
            OpenAIError: En cas d'erreur API ou de réseau
            ValueError: En cas de réponse JSON invalide
        """
        system_msg = system_message or "Tu es un assistant pédagogique spécialisé. Réponds UNIQUEMENT en JSON valide."
        
        messages = [
            {"role": "system", "content": system_msg},
            {"role": "user", "content": prompt}
        ]
        
        with self._performance_monitor("JSON Request"):
            try:
                raw_response = self._make_completion_request(messages, **kwargs)
                cleaned_response = self._clean_json_response(raw_response)
                parsed_data = json.loads(cleaned_response)
                validated_data = self._validate_json_structure(parsed_data)
                
                logger.debug(f"✅ JSON parsé avec succès : {len(str(validated_data))} caractères")
                return validated_data
                
            except json.JSONDecodeError as e:
                logger.error(f"❌ Erreur parsing JSON : {e}")
                logger.debug(f"📄 Réponse brute : {raw_response[:500]}...")
                raise ValueError(f"Réponse JSON invalide : {e}") from e
            
            except Exception as e:
                logger.error(f"❌ Erreur inattendue : {e}")
                raise OpenAIError(f"Erreur lors du traitement JSON : {e}") from e
    
    def ask_raw(self, prompt: str, system_message: str = None, **kwargs) -> str:
        """
        Demande une réponse texte brute à OpenAI
        
        Args:
            prompt: Le prompt utilisateur
            system_message: Message système optionnel
            **kwargs: Paramètres supplémentaires pour l'API OpenAI
            
        Returns:
            Réponse texte brute
            
        Raises:
            OpenAIError: En cas d'erreur API ou de réseau
        """
        system_msg = system_message or "Tu es un assistant pédagogique."
        
        messages = [
            {"role": "system", "content": system_msg},
            {"role": "user", "content": prompt}
        ]
        
        with self._performance_monitor("Raw Request"):
            try:
                response = self._make_completion_request(messages, **kwargs)
                logger.debug(f"✅ Réponse texte reçue : {len(response)} caractères")
                return response
                
            except Exception as e:
                logger.error(f"❌ Erreur requête raw : {e}")
                raise OpenAIError(f"Erreur lors de la requête texte : {e}") from e
    
    def ask_conversation(self, messages: List[Dict[str, str]], **kwargs) -> str:
        """
        Permet une conversation multi-tours avec OpenAI
        
        Args:
            messages: Liste des messages de conversation
            **kwargs: Paramètres supplémentaires
            
        Returns:
            Réponse de l'assistant
        """
        with self._performance_monitor("Conversation Request"):
            try:
                response = self._make_completion_request(messages, **kwargs)
                logger.debug(f"✅ Conversation : {len(messages)} messages -> {len(response)} caractères")
                return response
                
            except Exception as e:
                logger.error(f"❌ Erreur conversation : {e}")
                raise OpenAIError(f"Erreur lors de la conversation : {e}") from e
    
    def get_metrics(self) -> Dict[str, Any]:
        """Retourne les métriques de performance"""
        return {
            "total_requests": self._request_count,
            "total_tokens": self._total_tokens,
            "current_model": self.config.model,
            "average_tokens_per_request": self._total_tokens / max(self._request_count, 1)
        }

# Instance globale par défaut (rétrocompatibilité)
_default_client = OpenAIClient()

# Fonctions de rétrocompatibilité
def ask_openai_json(prompt: str) -> dict:
    """
    Demande une réponse JSON à OpenAI

    Args:
        prompt: Le prompt utilisateur

    Returns:
        Dict contenant la réponse JSON parsée
    """
    return _default_client.ask_json(prompt)

def ask_openai_raw(prompt: str) -> str:
    """
    Demande une réponse texte brute à OpenAI

    Args:
        prompt: Le prompt utilisateur

    Returns:
        Réponse texte brute
    """
    return _default_client.ask_raw(prompt)

# Fonction utilitaire pour des usages avancés
def create_openai_client(model: str = OPENAI_4O_MODEL, temperature: float = OPENAI_TEMPERATURE, max_retries: int = OPENAI_MAX_RETRIES) -> OpenAIClient:
    """
    Créé un client OpenAI personnalisé

    Args:
        model: Le modèle OpenAI à utiliser
        temperature: La température de la réponse
        max_retries: Le nombre de tentatives de réessai en cas d'erreur
    """
    config = OpenAIConfig(
        model=model,
        temperature=temperature,
        max_retries=max_retries
    )
    return OpenAIClient(config=config)