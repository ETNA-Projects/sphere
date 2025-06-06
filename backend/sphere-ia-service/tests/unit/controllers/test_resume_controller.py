import pytest
from unittest.mock import AsyncMock, Mock, patch
from fastapi import HTTPException, UploadFile
from app.controllers.resume_controller import generate_resume_controller
from app.domain.resume.entities import Resume
from app.schemas.resume import ResumeSchema

@pytest.fixture
def mock_upload_file():
    """Mock d'un fichier uploadé"""
    mock_file = Mock(spec=UploadFile)
    mock_file.filename = "test.pdf"
    mock_file.content_type = "application/pdf"
    return mock_file

@pytest.fixture
def sample_resume():
    """Resume d'exemple pour les tests"""
    return Resume(summary="Ceci est un résumé du document analysé.")

@pytest.fixture
def sample_resume_schema():
    """Schema Resume d'exemple"""
    return ResumeSchema(summary="Ceci est un résumé du document analysé.")

class TestResumeController:
    """Tests pour le contrôleur Resume"""

    @pytest.mark.asyncio
    @patch('app.controllers.resume_controller.extract_text_from_file')
    @patch('app.controllers.resume_controller.generate_summary_from_text')
    @patch('app.controllers.resume_controller.entity_to_schema')
    async def test_generate_resume_controller_success(
        self, 
        mock_entity_to_schema, 
        mock_generate_summary, 
        mock_extract_text,
        mock_upload_file,
        sample_resume,
        sample_resume_schema
    ):
        """Test de génération de résumé avec succès"""
        # Arrange
        mock_extract_text.return_value = "Contenu du document à résumer"
        mock_generate_summary.return_value = sample_resume
        mock_entity_to_schema.return_value = sample_resume_schema
        
        # Act
        result = await generate_resume_controller(mock_upload_file, "fr")
        
        # Assert
        assert result == sample_resume_schema
        mock_extract_text.assert_called_once_with(mock_upload_file)
        mock_generate_summary.assert_called_once_with("Contenu du document à résumer", "fr")
        mock_entity_to_schema.assert_called_once_with(sample_resume)

    @pytest.mark.asyncio
    @patch('app.controllers.resume_controller.extract_text_from_file')
    async def test_generate_resume_controller_file_extraction_error(
        self, 
        mock_extract_text,
        mock_upload_file
    ):
        """Test d'erreur lors de l'extraction du fichier"""
        # Arrange
        mock_extract_text.side_effect = Exception("Erreur d'extraction de fichier")
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await generate_resume_controller(mock_upload_file, "fr")
        
        assert exc_info.value.status_code == 500
        assert "Erreur d'extraction de fichier" in str(exc_info.value.detail)

    @pytest.mark.asyncio
    @patch('app.controllers.resume_controller.extract_text_from_file')
    @patch('app.controllers.resume_controller.generate_summary_from_text')
    async def test_generate_resume_controller_usecase_error(
        self, 
        mock_generate_summary, 
        mock_extract_text,
        mock_upload_file
    ):
        """Test d'erreur lors de la génération du résumé"""
        # Arrange
        mock_extract_text.return_value = "Contenu du document"
        mock_generate_summary.side_effect = ValueError("Erreur de validation IA")
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await generate_resume_controller(mock_upload_file, "fr")
        
        assert exc_info.value.status_code == 500
        assert "Erreur de validation IA" in str(exc_info.value.detail)

    @pytest.mark.asyncio
    @patch('app.controllers.resume_controller.extract_text_from_file')
    @patch('app.controllers.resume_controller.generate_summary_from_text')
    @patch('app.controllers.resume_controller.entity_to_schema')
    async def test_generate_resume_controller_mapping_error(
        self, 
        mock_entity_to_schema, 
        mock_generate_summary, 
        mock_extract_text,
        mock_upload_file,
        sample_resume
    ):
        """Test d'erreur lors du mapping"""
        # Arrange
        mock_extract_text.return_value = "Contenu du document"
        mock_generate_summary.return_value = sample_resume
        mock_entity_to_schema.side_effect = Exception("Erreur de mapping")
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await generate_resume_controller(mock_upload_file, "fr")
        
        assert exc_info.value.status_code == 500
        assert "Erreur de mapping" in str(exc_info.value.detail)

    @pytest.mark.asyncio
    @patch('app.controllers.resume_controller.extract_text_from_file')
    @patch('app.controllers.resume_controller.generate_summary_from_text')
    @patch('app.controllers.resume_controller.entity_to_schema')
    async def test_generate_resume_controller_english_language(
        self, 
        mock_entity_to_schema, 
        mock_generate_summary, 
        mock_extract_text,
        mock_upload_file,
        sample_resume,
        sample_resume_schema
    ):
        """Test de génération de résumé en anglais"""
        # Arrange
        mock_extract_text.return_value = "Document content to summarize"
        mock_generate_summary.return_value = sample_resume
        mock_entity_to_schema.return_value = sample_resume_schema
        
        # Act
        result = await generate_resume_controller(mock_upload_file, "en")
        
        # Assert
        assert result == sample_resume_schema
        mock_generate_summary.assert_called_once_with("Document content to summarize", "en")

    @pytest.mark.asyncio
    @patch('app.controllers.resume_controller.extract_text_from_file')
    @patch('app.controllers.resume_controller.generate_summary_from_text')
    @patch('app.controllers.resume_controller.entity_to_schema')
    async def test_generate_resume_controller_empty_text(
        self, 
        mock_entity_to_schema, 
        mock_generate_summary, 
        mock_extract_text,
        mock_upload_file,
        sample_resume,
        sample_resume_schema
    ):
        """Test avec un texte vide extrait"""
        # Arrange
        mock_extract_text.return_value = ""
        mock_generate_summary.return_value = sample_resume
        mock_entity_to_schema.return_value = sample_resume_schema
        
        # Act
        result = await generate_resume_controller(mock_upload_file, "fr")
        
        # Assert
        assert result == sample_resume_schema
        mock_generate_summary.assert_called_once_with("", "fr")
