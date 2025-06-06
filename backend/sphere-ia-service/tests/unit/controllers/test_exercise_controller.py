import pytest
from unittest.mock import AsyncMock, Mock, patch
from fastapi import HTTPException, UploadFile
from fastapi.responses import StreamingResponse
from app.controllers.exercise_controller import generate_exercise_pdf_controller
from app.domain.exercise.entities import ExerciseList, Exercise
from io import BytesIO

@pytest.fixture
def mock_upload_file():
    """Mock d'un fichier uploadé"""
    mock_file = Mock(spec=UploadFile)
    mock_file.filename = "test.pdf"
    mock_file.content_type = "application/pdf"
    mock_file.read = AsyncMock(return_value=b"fake pdf content")
    return mock_file

@pytest.fixture
def sample_exercise_list():
    """ExerciseList d'exemple pour les tests"""
    return ExerciseList(exercises=[
        Exercise(
            title="Exercice 1",
            instruction="Réalisez cet exercice pratique"
        ),
        Exercise(
            title="Exercice 2", 
            instruction="Analysez le document fourni"
        )
    ])

@pytest.fixture
def mock_pdf_buffer():
    """Mock d'un buffer PDF"""
    buffer = BytesIO()
    buffer.write(b"fake pdf content")
    buffer.seek(0)
    return buffer

class TestExerciseController:
    """Tests pour le contrôleur Exercise"""

    @pytest.mark.asyncio
    @patch('app.controllers.exercise_controller.extract_text_from_pdf_bytes')
    @patch('app.controllers.exercise_controller.generate_exercises_from_text')
    @patch('app.controllers.exercise_controller.generate_exercises_pdf')
    async def test_generate_exercise_pdf_controller_success(
        self, 
        mock_generate_pdf, 
        mock_generate_exercises, 
        mock_extract_text,
        mock_upload_file,
        sample_exercise_list,
        mock_pdf_buffer
    ):
        """Test de génération de PDF d'exercices avec succès"""
        # Arrange
        mock_extract_text.return_value = "Contenu du document PDF"
        mock_generate_exercises.return_value = sample_exercise_list
        mock_generate_pdf.return_value = mock_pdf_buffer
        
        # Act
        result = await generate_exercise_pdf_controller(mock_upload_file, "fr")
        
        # Assert
        assert isinstance(result, StreamingResponse)
        assert result.media_type == "application/pdf"
        assert result.headers["Content-Disposition"] == "attachment; filename=exercises.pdf"
        
        mock_upload_file.read.assert_called_once()
        mock_extract_text.assert_called_once_with(b"fake pdf content")
        mock_generate_exercises.assert_called_once_with("Contenu du document PDF", "fr")
        mock_generate_pdf.assert_called_once_with(sample_exercise_list)

    @pytest.mark.asyncio
    @patch('app.controllers.exercise_controller.extract_text_from_pdf_bytes')
    async def test_generate_exercise_pdf_controller_file_read_error(
        self, 
        mock_upload_file
    ):
        """Test d'erreur lors de la lecture du fichier"""
        # Arrange
        mock_upload_file.read.side_effect = Exception("Erreur de lecture fichier")
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await generate_exercise_pdf_controller(mock_upload_file, "fr")
        
        assert exc_info.value.status_code == 500
        assert "Une erreur est survenue lors de la génération du PDF." in str(exc_info.value.detail)

    @pytest.mark.asyncio
    @patch('app.controllers.exercise_controller.extract_text_from_pdf_bytes')
    async def test_generate_exercise_pdf_controller_empty_text_error(
        self, 
        mock_extract_text,
        mock_upload_file
    ):
        """Test d'erreur avec texte vide"""
        # Arrange
        mock_extract_text.return_value = ""
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await generate_exercise_pdf_controller(mock_upload_file, "fr")
        
        assert exc_info.value.status_code == 400
        assert "Le fichier est vide ou le texte n'a pas pu être extrait." in str(exc_info.value.detail)

    @pytest.mark.asyncio
    @patch('app.controllers.exercise_controller.extract_text_from_pdf_bytes')
    async def test_generate_exercise_pdf_controller_whitespace_only_text_error(
        self, 
        mock_extract_text,
        mock_upload_file
    ):
        """Test d'erreur avec texte contenant seulement des espaces"""
        # Arrange
        mock_extract_text.return_value = "   \n\t  "
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await generate_exercise_pdf_controller(mock_upload_file, "fr")
        
        assert exc_info.value.status_code == 400
        assert "Le fichier est vide ou le texte n'a pas pu être extrait." in str(exc_info.value.detail)

    @pytest.mark.asyncio
    @patch('app.controllers.exercise_controller.extract_text_from_pdf_bytes')
    @patch('app.controllers.exercise_controller.generate_exercises_from_text')
    async def test_generate_exercise_pdf_controller_usecase_error(
        self, 
        mock_generate_exercises, 
        mock_extract_text,
        mock_upload_file
    ):
        """Test d'erreur lors de la génération des exercices"""
        # Arrange
        mock_extract_text.return_value = "Contenu du document"
        mock_generate_exercises.side_effect = ValueError("Erreur de génération IA")
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await generate_exercise_pdf_controller(mock_upload_file, "fr")
        
        assert exc_info.value.status_code == 400
        assert "Erreur de génération IA" in str(exc_info.value.detail)

    @pytest.mark.asyncio
    @patch('app.controllers.exercise_controller.extract_text_from_pdf_bytes')
    @patch('app.controllers.exercise_controller.generate_exercises_from_text')
    @patch('app.controllers.exercise_controller.generate_exercises_pdf')
    async def test_generate_exercise_pdf_controller_pdf_generation_error(
        self, 
        mock_generate_pdf, 
        mock_generate_exercises, 
        mock_extract_text,
        mock_upload_file,
        sample_exercise_list
    ):
        """Test d'erreur lors de la génération du PDF"""
        # Arrange
        mock_extract_text.return_value = "Contenu du document"
        mock_generate_exercises.return_value = sample_exercise_list
        mock_generate_pdf.side_effect = Exception("Erreur génération PDF")
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await generate_exercise_pdf_controller(mock_upload_file, "fr")
        
        assert exc_info.value.status_code == 500
        assert "Une erreur est survenue lors de la génération du PDF." in str(exc_info.value.detail)

    @pytest.mark.asyncio
    @patch('app.controllers.exercise_controller.extract_text_from_pdf_bytes')
    @patch('app.controllers.exercise_controller.generate_exercises_from_text')
    @patch('app.controllers.exercise_controller.generate_exercises_pdf')
    async def test_generate_exercise_pdf_controller_english_language(
        self, 
        mock_generate_pdf, 
        mock_generate_exercises, 
        mock_extract_text,
        mock_upload_file,
        sample_exercise_list,
        mock_pdf_buffer
    ):
        """Test de génération de PDF d'exercices en anglais"""
        # Arrange
        mock_extract_text.return_value = "Document content in English"
        mock_generate_exercises.return_value = sample_exercise_list
        mock_generate_pdf.return_value = mock_pdf_buffer
        
        # Act
        result = await generate_exercise_pdf_controller(mock_upload_file, "en")
        
        # Assert
        assert isinstance(result, StreamingResponse)
        mock_generate_exercises.assert_called_once_with("Document content in English", "en")

    @pytest.mark.asyncio
    @patch('app.controllers.exercise_controller.extract_text_from_pdf_bytes')
    async def test_generate_exercise_pdf_controller_extraction_error(
        self, 
        mock_extract_text,
        mock_upload_file
    ):
        """Test d'erreur lors de l'extraction du texte PDF"""
        # Arrange
        mock_extract_text.side_effect = Exception("Erreur d'extraction PDF")
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await generate_exercise_pdf_controller(mock_upload_file, "fr")
        
        assert exc_info.value.status_code == 500
        assert "Une erreur est survenue lors de la génération du PDF." in str(exc_info.value.detail)
