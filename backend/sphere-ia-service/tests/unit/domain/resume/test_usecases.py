import pytest
from unittest.mock import patch, Mock
from pydantic import ValidationError
from app.domain.resume.usecases import generate_summary_from_text
from app.domain.resume.entities import Resume
from app.schemas.resume import ResumeSchema

@pytest.fixture
def sample_openai_response():
    """Réponse OpenAI d'exemple"""
    return {
        "summary": "Ceci est un résumé généré par l'IA du document fourni. Il contient les points clés et les informations essentielles."
    }

@pytest.fixture
def sample_resume():
    """Resume d'exemple pour les tests"""
    return Resume(summary="Ceci est un résumé généré par l'IA du document fourni. Il contient les points clés et les informations essentielles.")

@pytest.fixture
def sample_resume_schema():
    """Schema Resume d'exemple"""
    return ResumeSchema(summary="Ceci est un résumé généré par l'IA du document fourni. Il contient les points clés et les informations essentielles.")

class TestGenerateSummaryFromText:
    """Tests pour le usecase generate_summary_from_text"""

    @patch('app.domain.resume.usecases.build_summary_prompt')
    @patch('app.domain.resume.usecases.ask_openai_json')
    @patch('app.domain.resume.usecases.schema_to_entity')
    def test_generate_summary_from_text_success(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_resume,
        sample_resume_schema
    ):
        """Test de génération de résumé avec succès"""
        # Arrange
        text = "Contenu du document à résumer avec beaucoup d'informations importantes."
        lang = "fr"
        expected_prompt = "Prompt généré pour le résumé"
        
        mock_build_prompt.return_value = expected_prompt
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_resume
        
        # Mock de ResumeSchema.parse_obj
        with patch('app.domain.resume.usecases.ResumeSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_resume_schema
            
            # Act
            result = generate_summary_from_text(text, lang)
            
            # Assert
            assert result == sample_resume
            mock_build_prompt.assert_called_once_with(text, lang)
            mock_ask_openai_json.assert_called_once_with(expected_prompt)
            mock_parse_obj.assert_called_once_with(sample_openai_response)
            mock_schema_to_entity.assert_called_once_with(sample_resume_schema)

    @patch('app.domain.resume.usecases.build_summary_prompt')
    @patch('app.domain.resume.usecases.ask_openai_json')
    def test_generate_summary_from_text_openai_error(
        self,
        mock_ask_openai_json,
        mock_build_prompt
    ):
        """Test d'erreur lors de l'appel OpenAI"""
        # Arrange
        text = "Contenu du document"
        lang = "fr"
        mock_build_prompt.return_value = "Prompt"
        mock_ask_openai_json.side_effect = Exception("Erreur OpenAI API")
        
        # Act & Assert
        with pytest.raises(Exception) as exc_info:
            generate_summary_from_text(text, lang)
        
        assert "Erreur OpenAI API" in str(exc_info.value)

    @patch('app.domain.resume.usecases.build_summary_prompt')
    @patch('app.domain.resume.usecases.ask_openai_json')
    def test_generate_summary_from_text_validation_error(
        self,
        mock_ask_openai_json,
        mock_build_prompt
    ):
        """Test d'erreur de validation Pydantic"""
        # Arrange
        text = "Contenu du document"
        lang = "fr"
        invalid_response = {"invalid_field": "data structure incorrecte"}
        
        mock_build_prompt.return_value = "Prompt"
        mock_ask_openai_json.return_value = invalid_response
        
        # Mock de ResumeSchema.parse_obj pour lever une ValidationError
        with patch('app.domain.resume.usecases.ResumeSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.side_effect = ValidationError.from_exception_data("ResumeSchema", [{"type": "missing", "loc": ("summary",), "msg": "Field required"}])
            
            # Act & Assert
            with pytest.raises(ValueError) as exc_info:
                generate_summary_from_text(text, lang)
            
            assert "Erreur de validation IA" in str(exc_info.value)

    @patch('app.domain.resume.usecases.build_summary_prompt')
    @patch('app.domain.resume.usecases.ask_openai_json')
    @patch('app.domain.resume.usecases.schema_to_entity')
    def test_generate_summary_from_text_english_language(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_resume,
        sample_resume_schema
    ):
        """Test de génération de résumé en anglais"""
        # Arrange
        text = "Document content to summarize with important information."
        lang = "en"
        expected_prompt = "English prompt for summary"
        
        mock_build_prompt.return_value = expected_prompt
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_resume
        
        with patch('app.domain.resume.usecases.ResumeSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_resume_schema
            
            # Act
            result = generate_summary_from_text(text, lang)
            
            # Assert
            assert result == sample_resume
            mock_build_prompt.assert_called_once_with(text, lang)

    @patch('app.domain.resume.usecases.build_summary_prompt')
    @patch('app.domain.resume.usecases.ask_openai_json')
    @patch('app.domain.resume.usecases.schema_to_entity')
    def test_generate_summary_from_text_empty_text(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_resume,
        sample_resume_schema
    ):
        """Test avec un texte vide"""
        # Arrange
        text = ""
        lang = "fr"
        
        mock_build_prompt.return_value = "Prompt with empty text"
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_resume
        
        with patch('app.domain.resume.usecases.ResumeSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_resume_schema
            
            # Act
            result = generate_summary_from_text(text, lang)
            
            # Assert
            assert result == sample_resume
            mock_build_prompt.assert_called_once_with("", lang)

    @patch('app.domain.resume.usecases.build_summary_prompt')
    @patch('app.domain.resume.usecases.ask_openai_json')
    @patch('app.domain.resume.usecases.schema_to_entity')
    def test_generate_summary_from_text_mapping_error(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_resume_schema
    ):
        """Test d'erreur lors du mapping schema vers entité"""
        # Arrange
        text = "Contenu du document"
        lang = "fr"
        
        mock_build_prompt.return_value = "Prompt"
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.side_effect = Exception("Erreur de mapping")
        
        with patch('app.domain.resume.usecases.ResumeSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_resume_schema
            
            # Act & Assert
            with pytest.raises(Exception) as exc_info:
                generate_summary_from_text(text, lang)
            
            assert "Erreur de mapping" in str(exc_info.value)

    @patch('app.domain.resume.usecases.build_summary_prompt')
    @patch('app.domain.resume.usecases.ask_openai_json')
    @patch('app.domain.resume.usecases.schema_to_entity')
    def test_generate_summary_from_text_long_text(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_resume,
        sample_resume_schema
    ):
        """Test avec un texte très long"""
        # Arrange
        text = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " * 500  # Texte très long
        lang = "fr"
        
        mock_build_prompt.return_value = "Prompt for long text"
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_resume
        
        with patch('app.domain.resume.usecases.ResumeSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_resume_schema
            
            # Act
            result = generate_summary_from_text(text, lang)
            
            # Assert
            assert result == sample_resume
            mock_build_prompt.assert_called_once_with(text, lang)

    @patch('app.domain.resume.usecases.build_summary_prompt')
    @patch('app.domain.resume.usecases.ask_openai_json')
    @patch('app.domain.resume.usecases.schema_to_entity')
    def test_generate_summary_from_text_special_characters(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_resume,
        sample_resume_schema
    ):
        """Test avec des caractères spéciaux dans le texte"""
        # Arrange
        text = "Texte avec caractères spéciaux: éàù, ñ, ç, €, £, @, #, %, &, *"
        lang = "fr"
        
        mock_build_prompt.return_value = "Prompt with special characters"
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_resume
        
        with patch('app.domain.resume.usecases.ResumeSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_resume_schema
            
            # Act
            result = generate_summary_from_text(text, lang)
            
            # Assert
            assert result == sample_resume
            mock_build_prompt.assert_called_once_with(text, lang)
