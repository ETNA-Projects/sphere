import pytest
from unittest.mock import patch, Mock
from pydantic import ValidationError
from app.domain.exercise.usecases import generate_exercises_from_text
from app.domain.exercise.entities import ExerciseList, Exercise
from app.schemas.exercise import ExerciseListSchema, ExerciseSchema

@pytest.fixture
def sample_openai_response():
    """Réponse OpenAI d'exemple"""
    return {
        "exercises": [
            {
                "title": "Exercice d'analyse critique",
                "instruction": "Analysez les arguments présentés dans le texte"
            },
            {
                "title": "Exercice de synthèse",
                "instruction": "Rédigez un résumé des points clés"
            },
            {
                "title": "Exercice d'évaluation",
                "instruction": "Évaluez la pertinence des conclusions"
            }
        ]
    }

@pytest.fixture
def sample_exercise_list():
    """ExerciseList d'exemple"""
    return ExerciseList(exercises=[
        Exercise(
            title="Exercice d'analyse critique",
            instruction="Analysez les arguments présentés dans le texte"
        ),
        Exercise(
            title="Exercice de synthèse",
            instruction="Rédigez un résumé des points clés"
        ),
        Exercise(
            title="Exercice d'évaluation",
            instruction="Évaluez la pertinence des conclusions"
        )
    ])

@pytest.fixture
def sample_exercise_list_schema():
    """ExerciseListSchema d'exemple"""
    return ExerciseListSchema(exercises=[
        ExerciseSchema(
            title="Exercice d'analyse critique",
            instruction="Analysez les arguments présentés dans le texte"
        ),
        ExerciseSchema(
            title="Exercice de synthèse",
            instruction="Rédigez un résumé des points clés"
        ),
        ExerciseSchema(
            title="Exercice d'évaluation",
            instruction="Évaluez la pertinence des conclusions"
        )
    ])

class TestGenerateExercisesFromText:
    """Tests pour le usecase generate_exercises_from_text"""

    @patch('app.domain.exercise.usecases.build_exercise_prompt')
    @patch('app.domain.exercise.usecases.ask_openai_json')
    @patch('app.domain.exercise.usecases.schema_to_entity')
    def test_generate_exercises_from_text_success(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_exercise_list,
        sample_exercise_list_schema
    ):
        """Test de génération d'exercices avec succès"""
        # Arrange
        text = "Contenu du document à analyser"
        lang = "fr"
        expected_prompt = "Prompt généré pour les exercices"
        
        mock_build_prompt.return_value = expected_prompt
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_exercise_list
        
        # Mock de ExerciseListSchema.parse_obj
        with patch('app.domain.exercise.usecases.ExerciseListSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_exercise_list_schema
            
            # Act
            result = generate_exercises_from_text(text, lang)
            
            # Assert
            assert result == sample_exercise_list
            mock_build_prompt.assert_called_once_with(text, lang)
            mock_ask_openai_json.assert_called_once_with(expected_prompt)
            mock_parse_obj.assert_called_once_with(sample_openai_response)
            mock_schema_to_entity.assert_called_once_with(sample_exercise_list_schema)

    @patch('app.domain.exercise.usecases.build_exercise_prompt')
    @patch('app.domain.exercise.usecases.ask_openai_json')
    def test_generate_exercises_from_text_openai_error(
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
            generate_exercises_from_text(text, lang)
        
        assert "Erreur OpenAI" in str(exc_info.value)

    @patch('app.domain.exercise.usecases.build_exercise_prompt')
    @patch('app.domain.exercise.usecases.ask_openai_json')
    def test_generate_exercises_from_text_validation_error(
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
        
        # Mock de ExerciseListSchema.parse_obj pour lever une ValidationError
        with patch('app.domain.exercise.usecases.ExerciseListSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.side_effect = ValidationError.from_exception_data("ExerciseListSchema", [{"type": "missing", "loc": ("exercises",), "msg": "Field required"}])
            
            # Act & Assert
            with pytest.raises(ValueError) as exc_info:
                generate_exercises_from_text(text, lang)
            
            assert "Erreur de validation IA" in str(exc_info.value)

    @patch('app.domain.exercise.usecases.build_exercise_prompt')
    @patch('app.domain.exercise.usecases.ask_openai_json')
    @patch('app.domain.exercise.usecases.schema_to_entity')
    def test_generate_exercises_from_text_english_language(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_exercise_list,
        sample_exercise_list_schema
    ):
        """Test de génération d'exercices en anglais"""
        # Arrange
        text = "Document content to analyze"
        lang = "en"
        expected_prompt = "English prompt for exercises"
        
        mock_build_prompt.return_value = expected_prompt
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_exercise_list
        
        with patch('app.domain.exercise.usecases.ExerciseListSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_exercise_list_schema
            
            # Act
            result = generate_exercises_from_text(text, lang)
            
            # Assert
            assert result == sample_exercise_list
            mock_build_prompt.assert_called_once_with(text, lang)

    @patch('app.domain.exercise.usecases.build_exercise_prompt')
    @patch('app.domain.exercise.usecases.ask_openai_json')
    @patch('app.domain.exercise.usecases.schema_to_entity')
    def test_generate_exercises_from_text_empty_text(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_exercise_list,
        sample_exercise_list_schema
    ):
        """Test avec un texte vide"""
        # Arrange
        text = ""
        lang = "fr"
        
        mock_build_prompt.return_value = "Prompt with empty text"
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_exercise_list
        
        with patch('app.domain.exercise.usecases.ExerciseListSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_exercise_list_schema
            
            # Act
            result = generate_exercises_from_text(text, lang)
            
            # Assert
            assert result == sample_exercise_list
            mock_build_prompt.assert_called_once_with("", lang)

    @patch('app.domain.exercise.usecases.build_exercise_prompt')
    @patch('app.domain.exercise.usecases.ask_openai_json')
    @patch('app.domain.exercise.usecases.schema_to_entity')
    def test_generate_exercises_from_text_mapping_error(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_exercise_list_schema
    ):
        """Test d'erreur lors du mapping schema vers entité"""
        # Arrange
        text = "Contenu du document"
        lang = "fr"
        
        mock_build_prompt.return_value = "Prompt"
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.side_effect = Exception("Erreur de mapping")
        
        with patch('app.domain.exercise.usecases.ExerciseListSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_exercise_list_schema
            
            # Act & Assert
            with pytest.raises(Exception) as exc_info:
                generate_exercises_from_text(text, lang)
            
            assert "Erreur de mapping" in str(exc_info.value)

    @patch('app.domain.exercise.usecases.build_exercise_prompt')
    @patch('app.domain.exercise.usecases.ask_openai_json')
    @patch('app.domain.exercise.usecases.schema_to_entity')
    def test_generate_exercises_from_text_long_text(
        self,
        mock_schema_to_entity,
        mock_ask_openai_json,
        mock_build_prompt,
        sample_openai_response,
        sample_exercise_list,
        sample_exercise_list_schema
    ):
        """Test avec un texte très long"""
        # Arrange
        text = "Lorem ipsum " * 1000  # Texte très long
        lang = "fr"
        
        mock_build_prompt.return_value = "Prompt for long text"
        mock_ask_openai_json.return_value = sample_openai_response
        mock_schema_to_entity.return_value = sample_exercise_list
        
        with patch('app.domain.exercise.usecases.ExerciseListSchema.parse_obj') as mock_parse_obj:
            mock_parse_obj.return_value = sample_exercise_list_schema
            
            # Act
            result = generate_exercises_from_text(text, lang)
            
            # Assert
            assert result == sample_exercise_list
            mock_build_prompt.assert_called_once_with(text, lang)
