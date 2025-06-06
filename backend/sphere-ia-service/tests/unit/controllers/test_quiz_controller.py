import pytest
from unittest.mock import AsyncMock, Mock, patch
from fastapi import HTTPException, UploadFile
from app.controllers.quiz_controller import generate_quiz_controller
from app.domain.quiz.entities import Quiz, QuizQuestion
from app.schemas.quiz import QuizSchema, QuizQuestionSchema

@pytest.fixture
def mock_upload_file():
    """Mock d'un fichier uploadé"""
    mock_file = Mock(spec=UploadFile)
    mock_file.filename = "test.pdf"
    mock_file.content_type = "application/pdf"
    return mock_file

@pytest.fixture
def sample_quiz():
    """Quiz d'exemple pour les tests"""
    return Quiz(questions=[
        QuizQuestion(
            question="Quelle est la capitale de la France ?",
            choices=["Paris", "Lyon", "Marseille", "Toulouse"],
            answer="Paris"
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
        )
    ])

class TestQuizController:
    """Tests pour le contrôleur Quiz"""

    @pytest.mark.asyncio
    @patch('app.controllers.quiz_controller.extract_text_from_file')
    @patch('app.controllers.quiz_controller.generate_quiz_from_text')
    @patch('app.controllers.quiz_controller.entity_to_schema')
    async def test_generate_quiz_controller_success(
        self, 
        mock_entity_to_schema, 
        mock_generate_quiz, 
        mock_extract_text,
        mock_upload_file,
        sample_quiz,
        sample_quiz_schema
    ):
        """Test de génération de quiz avec succès"""
        # Arrange
        mock_extract_text.return_value = "Contenu du document"
        mock_generate_quiz.return_value = sample_quiz
        mock_entity_to_schema.return_value = sample_quiz_schema
        
        # Act
        result = await generate_quiz_controller(mock_upload_file, "fr")
        
        # Assert
        assert result == sample_quiz_schema
        mock_extract_text.assert_called_once_with(mock_upload_file)
        mock_generate_quiz.assert_called_once_with("Contenu du document", "fr")
        mock_entity_to_schema.assert_called_once_with(sample_quiz)

    @pytest.mark.asyncio
    @patch('app.controllers.quiz_controller.extract_text_from_file')
    async def test_generate_quiz_controller_file_extraction_error(
        self, 
        mock_extract_text,
        mock_upload_file
    ):
        """Test d'erreur lors de l'extraction du fichier"""
        # Arrange
        mock_extract_text.side_effect = Exception("Erreur d'extraction")
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await generate_quiz_controller(mock_upload_file, "fr")
        
        assert exc_info.value.status_code == 500
        assert "Erreur d'extraction" in str(exc_info.value.detail)

    @pytest.mark.asyncio
    @patch('app.controllers.quiz_controller.extract_text_from_file')
    @patch('app.controllers.quiz_controller.generate_quiz_from_text')
    async def test_generate_quiz_controller_usecase_error(
        self, 
        mock_generate_quiz, 
        mock_extract_text,
        mock_upload_file
    ):
        """Test d'erreur lors de la génération du quiz"""
        # Arrange
        mock_extract_text.return_value = "Contenu du document"
        mock_generate_quiz.side_effect = ValueError("Erreur de génération IA")
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await generate_quiz_controller(mock_upload_file, "fr")
        
        assert exc_info.value.status_code == 500
        assert "Erreur de génération IA" in str(exc_info.value.detail)

    @pytest.mark.asyncio
    @patch('app.controllers.quiz_controller.extract_text_from_file')
    @patch('app.controllers.quiz_controller.generate_quiz_from_text')
    @patch('app.controllers.quiz_controller.entity_to_schema')
    async def test_generate_quiz_controller_mapping_error(
        self, 
        mock_entity_to_schema, 
        mock_generate_quiz, 
        mock_extract_text,
        mock_upload_file,
        sample_quiz
    ):
        """Test d'erreur lors du mapping"""
        # Arrange
        mock_extract_text.return_value = "Contenu du document"
        mock_generate_quiz.return_value = sample_quiz
        mock_entity_to_schema.side_effect = Exception("Erreur de mapping")
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await generate_quiz_controller(mock_upload_file, "fr")
        
        assert exc_info.value.status_code == 500
        assert "Erreur de mapping" in str(exc_info.value.detail)

    @pytest.mark.asyncio
    @patch('app.controllers.quiz_controller.extract_text_from_file')
    @patch('app.controllers.quiz_controller.generate_quiz_from_text')
    @patch('app.controllers.quiz_controller.entity_to_schema')
    async def test_generate_quiz_controller_different_language(
        self, 
        mock_entity_to_schema, 
        mock_generate_quiz, 
        mock_extract_text,
        mock_upload_file,
        sample_quiz,
        sample_quiz_schema
    ):
        """Test de génération de quiz en anglais"""
        # Arrange
        mock_extract_text.return_value = "Document content"
        mock_generate_quiz.return_value = sample_quiz
        mock_entity_to_schema.return_value = sample_quiz_schema
        
        # Act
        result = await generate_quiz_controller(mock_upload_file, "en")
        
        # Assert
        assert result == sample_quiz_schema
        mock_generate_quiz.assert_called_once_with("Document content", "en")
