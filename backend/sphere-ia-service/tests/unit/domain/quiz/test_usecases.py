import pytest
from unittest.mock import patch, Mock
from pydantic import ValidationError
from app.domain.quiz.usecases import generate_quiz_from_text
from app.domain.quiz.entities import Quiz, QuizQuestion
from app.schemas.quiz import QuizSchema, QuizQuestionSchema

@pytest.fixture
def sample_openai_response():
    """Réponse OpenAI d'exemple"""
    return {
        "questions": [
            {
                "question": "Quelle est la capitale de la France ?",
                "choices": ["Paris", "Lyon", "Marseille", "Toulouse"],
                "answer": "Paris"
            },
            {
                "question": "Quel est le plus grand océan du monde ?",
                "choices": ["Atlantique", "Pacifique", "Indien", "Arctique"],
                "answer": "Pacifique"
            }
        ]
    }

@pytest.fixture
def sample_quiz():
    """Quiz d'exemple pour les tests"""
    return Quiz(questions=[
        QuizQuestion(
            question="Quelle est la capitale de la France ?",
            choices=["Paris", "Lyon", "Marseille", "Toulouse"],
            answer="Paris"
        ),
        QuizQuestion(
            question="Quel est le plus grand océan du monde ?",
            choices=["Atlantique", "Pacifique", "Indien", "Arctique"],
            answer="Pacifique"
        )
    ])

@pytest.fixture
def sample_quiz_schema():
    """Schema Quiz d'exemple"""
    return QuizSchema(questions=[
        QuizQuestionSchema(
            question="Quelle est la capitale de la France ?",
            choices=["Paris", "Lyon", "Marseille", "Toulouse"],
            answer="Paris"
        ),
        QuizQuestionSchema(
            question="Quel est le plus grand océan du monde ?",
            choices=["Atlantique", "Pacifique", "Indien", "Arctique"],
            answer="Pacifique"
        )
    ])

class TestGenerateQuizFromText:
    """Tests pour le usecase generate_quiz_from_text"""

    @patch('app.domain.quiz.usecases.build_quiz_prompt')
    @patch('app.domain.quiz.usecases.ask_openai_json')
    @patch('app.domain.quiz.usecases.schema_to_entity')
    def test_generate_quiz_from_text_success(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_quiz,
        sample_quiz_schema
    ):
        """Test de génération de quiz avec succès"""
        # Arrange
        text = "Contenu du document à analyser"
        lang = "fr"
        expected_prompt = "Prompt généré pour le quiz"
        
        mock_build_prompt.return_value = expected_prompt
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_quiz
        
        # Mock de QuizSchema.parse_obj
        with patch('app.domain.quiz.usecases.QuizSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_quiz_schema
            
            # Act
            result = generate_quiz_from_text(text, lang)
            
            # Assert
            assert result == sample_quiz
            mock_build_prompt.assert_called_once_with(text, lang)
            mock_ask_openai_json.assert_called_once_with(expected_prompt)
            mock_parse_obj.assert_called_once_with(sample_openai_response)
            mock_schema_to_entity.assert_called_once_with(sample_quiz_schema)

    @patch('app.domain.quiz.usecases.build_quiz_prompt')
    @patch('app.domain.quiz.usecases.ask_openai_json')
    def test_generate_quiz_from_text_openai_error(
        self,
        mock_ask_openai_json,
        mock_build_prompt
    ):
        """Test d'erreur lors de l'appel OpenAI"""
        # Arrange
        text = "Contenu du document"
        lang = "fr"
        mock_build_prompt.return_value = "Prompt"
        mock_ask_openai_json.side_effect = Exception("Erreur OpenAI")
        
        # Act & Assert
        with pytest.raises(Exception) as exc_info:
            generate_quiz_from_text(text, lang)
        
        assert "Erreur OpenAI" in str(exc_info.value)

    @patch('app.domain.quiz.usecases.build_quiz_prompt')
    @patch('app.domain.quiz.usecases.ask_openai_json')
    def test_generate_quiz_from_text_validation_error(
        self,
        mock_ask_openai_json,
        mock_build_prompt
    ):
        """Test d'erreur de validation Pydantic"""
        # Arrange
        text = "Contenu du document"
        lang = "fr"
        invalid_response = {"invalid": "data structure"}
        
        mock_build_prompt.return_value = "Prompt"
        mock_ask_openai_json.return_value = invalid_response
        
        # Mock de QuizSchema.parse_obj pour lever une ValidationError
        with patch('app.domain.quiz.usecases.QuizSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.side_effect = ValidationError.from_exception_data("QuizSchema", [{"type": "missing", "loc": ("questions",), "msg": "Field required"}])
            
            # Act & Assert
            with pytest.raises(ValueError) as exc_info:
                generate_quiz_from_text(text, lang)
            
            assert "Erreur de validation IA" in str(exc_info.value)

    @patch('app.domain.quiz.usecases.build_quiz_prompt')
    @patch('app.domain.quiz.usecases.ask_openai_json')
    @patch('app.domain.quiz.usecases.schema_to_entity')
    def test_generate_quiz_from_text_english_language(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_quiz,
        sample_quiz_schema
    ):
        """Test de génération de quiz en anglais"""
        # Arrange
        text = "Document content to analyze"
        lang = "en"
        expected_prompt = "English prompt for quiz"
        
        mock_build_prompt.return_value = expected_prompt
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_quiz
        
        with patch('app.domain.quiz.usecases.QuizSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_quiz_schema
            
            # Act
            result = generate_quiz_from_text(text, lang)
            
            # Assert
            assert result == sample_quiz
            mock_build_prompt.assert_called_once_with(text, lang)

    @patch('app.domain.quiz.usecases.build_quiz_prompt')
    @patch('app.domain.quiz.usecases.ask_openai_json')
    @patch('app.domain.quiz.usecases.schema_to_entity')
    def test_generate_quiz_from_text_empty_text(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_quiz,
        sample_quiz_schema
    ):
        """Test avec un texte vide"""
        # Arrange
        text = ""
        lang = "fr"
        
        mock_build_prompt.return_value = "Prompt with empty text"
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_quiz
        
        with patch('app.domain.quiz.usecases.QuizSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_quiz_schema
            
            # Act
            result = generate_quiz_from_text(text, lang)
            
            # Assert
            assert result == sample_quiz
            mock_build_prompt.assert_called_once_with("", lang)

    @patch('app.domain.quiz.usecases.build_quiz_prompt')
    @patch('app.domain.quiz.usecases.ask_openai_json')
    @patch('app.domain.quiz.usecases.schema_to_entity')
    def test_generate_quiz_from_text_mapping_error(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_quiz_schema
    ):
        """Test d'erreur lors du mapping schema vers entité"""
        # Arrange
        text = "Contenu du document"
        lang = "fr"
        
        mock_build_prompt.return_value = "Prompt"
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.side_effect = Exception("Erreur de mapping")
        
        with patch('app.domain.quiz.usecases.QuizSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_quiz_schema
            
            # Act & Assert
            with pytest.raises(Exception) as exc_info:
                generate_quiz_from_text(text, lang)
            
            assert "Erreur de mapping" in str(exc_info.value)

    @patch('app.domain.quiz.usecases.build_quiz_prompt')
    @patch('app.domain.quiz.usecases.ask_openai_json')
    @patch('app.domain.quiz.usecases.schema_to_entity')
    def test_generate_quiz_from_text_long_text(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_quiz,
        sample_quiz_schema
    ):
        """Test avec un texte très long"""
        # Arrange
        text = "Lorem ipsum " * 1000  # Texte très long
        lang = "fr"
        
        mock_build_prompt.return_value = "Prompt for long text"
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_quiz
        
        with patch('app.domain.quiz.usecases.QuizSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_quiz_schema
            
            # Act
            result = generate_quiz_from_text(text, lang)
            
            # Assert
            assert result == sample_quiz
            mock_build_prompt.assert_called_once_with(text, lang)
