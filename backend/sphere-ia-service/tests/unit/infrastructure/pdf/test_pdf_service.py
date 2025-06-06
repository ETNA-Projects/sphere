import pytest
from unittest.mock import Mock, patch, MagicMock
from io import BytesIO

from app.infrastructure.pdf.pdf_service import extract_text_from_pdf
from app.infrastructure.pdf.generator.exercises_generator_pdf import generate_exercises_pdf
from app.domain.exercise.entities import ExerciseList, Exercise

@pytest.fixture
def sample_pdf_bytes():
    """Bytes PDF d'exemple"""
    return b"fake pdf content data"

@pytest.fixture
def sample_exercise_list():
    """ExerciseList d'exemple pour les tests"""
    return ExerciseList(exercises=[
        Exercise(
            title="Exercice d'analyse",
            instruction="Analysez le document fourni et répondez aux questions suivantes."
        ),
        Exercise(
            title="Exercice de synthèse",
            instruction="Rédigez une synthèse de 200 mots maximum."
        )
    ])

@pytest.fixture
def sample_exercises_dict():
    """Liste d'exercices au format dictionnaire"""
    return [
        {
            "title": "Exercice d'analyse",
            "instruction": "Analysez le document fourni et répondez aux questions suivantes."
        },
        {
            "title": "Exercice de synthèse",
            "instruction": "Rédigez une synthèse de 200 mots maximum."
        }
    ]

class TestExtractTextFromPdf:
    """Tests pour extract_text_from_pdf"""

    @patch('app.infrastructure.pdf.pdf_service.fitz.open')
    def test_extract_text_from_pdf_success(self, mock_fitz_open, sample_pdf_bytes):
        """Test d'extraction de texte PDF réussie"""
        # Arrange
        mock_doc = MagicMock()
        mock_page1 = MagicMock()
        mock_page2 = MagicMock()
        mock_page1.get_text.return_value = "Page 1 content"
        mock_page2.get_text.return_value = "Page 2 content"
        mock_doc.__iter__.return_value = [mock_page1, mock_page2]
        mock_doc.close = MagicMock()
        mock_fitz_open.return_value = mock_doc
        
        # Act
        result = extract_text_from_pdf(sample_pdf_bytes)
        
        # Assert
        assert result == "Page 1 content\nPage 2 content"
        mock_fitz_open.assert_called_once_with(stream=sample_pdf_bytes, filetype="pdf")
        mock_page1.get_text.assert_called_once()
        mock_page2.get_text.assert_called_once()
        mock_doc.close.assert_called_once()

    @patch('app.infrastructure.pdf.pdf_service.fitz.open')
    def test_extract_text_from_pdf_single_page(self, mock_fitz_open, sample_pdf_bytes):
        """Test avec PDF d'une seule page"""
        # Arrange
        mock_doc = MagicMock()
        mock_page = MagicMock()
        mock_page.get_text.return_value = "Single page text"
        mock_doc.__iter__.return_value = [mock_page]
        mock_doc.close = MagicMock()
        mock_fitz_open.return_value = mock_doc
        
        # Act
        result = extract_text_from_pdf(sample_pdf_bytes)
        
        # Assert
        assert result == "Single page text"
        mock_doc.close.assert_called_once()

    @patch('app.infrastructure.pdf.pdf_service.fitz.open')
    def test_extract_text_from_pdf_empty_pages(self, mock_fitz_open, sample_pdf_bytes):
        """Test avec pages vides"""
        # Arrange
        mock_doc = MagicMock()
        mock_page1 = MagicMock()
        mock_page2 = MagicMock()
        mock_page1.get_text.return_value = ""
        mock_page2.get_text.return_value = ""
        mock_doc.__iter__.return_value = [mock_page1, mock_page2]
        mock_doc.close = MagicMock()
        mock_fitz_open.return_value = mock_doc
        
        # Act
        result = extract_text_from_pdf(sample_pdf_bytes)
        
        # Assert
        assert result == "\n"

    @patch('app.infrastructure.pdf.pdf_service.fitz.open')
    def test_extract_text_from_pdf_no_pages(self, mock_fitz_open, sample_pdf_bytes):
        """Test avec PDF sans pages"""
        # Arrange
        mock_doc = MagicMock()
        mock_doc.__iter__.return_value = []
        mock_doc.close = MagicMock()
        mock_fitz_open.return_value = mock_doc
        
        # Act
        result = extract_text_from_pdf(sample_pdf_bytes)
        
        # Assert
        assert result == ""
        mock_doc.close.assert_called_once()

    @patch('app.infrastructure.pdf.pdf_service.fitz.open')
    def test_extract_text_from_pdf_with_special_characters(self, mock_fitz_open, sample_pdf_bytes):
        """Test avec caractères spéciaux et accents"""
        # Arrange
        mock_doc = MagicMock()
        mock_page = MagicMock()
        mock_page.get_text.return_value = "Texte français avec accents: éàù, ñ, ç, €"
        mock_doc.__iter__.return_value = [mock_page]
        mock_doc.close = MagicMock()
        mock_fitz_open.return_value = mock_doc
        
        # Act
        result = extract_text_from_pdf(sample_pdf_bytes)
        
        # Assert
        assert "éàù" in result
        assert "€" in result
        assert "ñ" in result

    @patch('app.infrastructure.pdf.pdf_service.fitz.open')
    def test_extract_text_from_pdf_error(self, mock_fitz_open, sample_pdf_bytes):
        """Test d'erreur lors de l'ouverture du PDF"""
        # Arrange
        mock_fitz_open.side_effect = Exception("Erreur PyMuPDF")
        
        # Act & Assert
        with pytest.raises(Exception) as exc_info:
            extract_text_from_pdf(sample_pdf_bytes)
        
        assert "Erreur PyMuPDF" in str(exc_info.value)

class TestGenerateExercisesPdf:
    """Tests pour generate_exercises_pdf"""

    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_header')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_metadata')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_exercise_block')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_footer')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.ModernPDFGenerator')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.SimpleDocTemplate')
    def test_generate_exercises_pdf_with_exercise_list(self, mock_simple_doc, mock_generator, mock_footer, mock_exercise_block, mock_metadata, mock_header, sample_exercise_list):
        """Test de génération PDF avec ExerciseList"""
        # Arrange
        mock_doc_instance = MagicMock()
        mock_simple_doc.return_value = mock_doc_instance
        mock_generator_instance = MagicMock()
        mock_generator.return_value = mock_generator_instance
        
        # Mock les fonctions de création d'éléments
        mock_header.return_value = [MagicMock()]
        mock_metadata.return_value = MagicMock()
        mock_exercise_block.return_value = [MagicMock(), MagicMock()]
        mock_footer.return_value = MagicMock()
        
        # Act
        result = generate_exercises_pdf(sample_exercise_list)
        
        # Assert
        assert isinstance(result, BytesIO)
        mock_simple_doc.assert_called_once()
        mock_doc_instance.build.assert_called_once()

    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_header')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_metadata')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_exercise_block')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_footer')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.ModernPDFGenerator')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.SimpleDocTemplate')
    def test_generate_exercises_pdf_with_dict_list(self, mock_simple_doc, mock_generator, mock_footer, mock_exercise_block, mock_metadata, mock_header, sample_exercises_dict):
        """Test de génération PDF avec liste de dictionnaires"""
        # Arrange
        mock_doc_instance = MagicMock()
        mock_simple_doc.return_value = mock_doc_instance
        mock_generator_instance = MagicMock()
        mock_generator.return_value = mock_generator_instance
        
        # Mock les fonctions de création d'éléments
        mock_header.return_value = [MagicMock()]
        mock_metadata.return_value = MagicMock()
        mock_exercise_block.return_value = [MagicMock(), MagicMock()]
        mock_footer.return_value = MagicMock()
        
        # Act
        result = generate_exercises_pdf(sample_exercises_dict)
        
        # Assert
        assert isinstance(result, BytesIO)
        mock_simple_doc.assert_called_once()
        mock_doc_instance.build.assert_called_once()

    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_simple_fallback_pdf')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.ModernPDFGenerator')
    def test_generate_exercises_pdf_fallback_on_error(self, mock_generator, mock_fallback, sample_exercise_list):
        """Test de fallback en cas d'erreur"""
        # Arrange
        mock_generator.side_effect = Exception("Erreur de génération PDF")
        mock_fallback_buffer = BytesIO(b"fallback pdf content")
        mock_fallback.return_value = mock_fallback_buffer
        
        # Act
        result = generate_exercises_pdf(sample_exercise_list)
        
        # Assert
        assert result == mock_fallback_buffer
        mock_fallback.assert_called_once()

    def test_generate_exercises_pdf_empty_exercises(self):
        """Test avec liste d'exercices vide"""
        # Arrange
        empty_exercise_list = ExerciseList(exercises=[])
        
        # Act
        with patch('app.infrastructure.pdf.generator.exercises_generator_pdf.ModernPDFGenerator') as mock_generator:
            with patch('app.infrastructure.pdf.generator.exercises_generator_pdf.SimpleDocTemplate') as mock_simple_doc:
                mock_doc_instance = MagicMock()
                mock_simple_doc.return_value = mock_doc_instance
                mock_generator_instance = MagicMock()
                mock_generator.return_value = mock_generator_instance
                
                result = generate_exercises_pdf(empty_exercise_list)
        
        # Assert
        assert isinstance(result, BytesIO)

    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_header')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_metadata')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_exercise_block')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_footer')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.ModernPDFGenerator')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.SimpleDocTemplate')
    def test_generate_exercises_pdf_multiple_exercises(self, mock_simple_doc, mock_generator, mock_footer, mock_create_block, mock_metadata, mock_header, sample_exercise_list):
        """Test avec plusieurs exercices"""
        # Arrange
        mock_doc_instance = MagicMock()
        mock_simple_doc.return_value = mock_doc_instance
        mock_generator_instance = MagicMock()
        mock_generator.return_value = mock_generator_instance
        
        # Mock les fonctions de création d'éléments
        mock_header.return_value = [MagicMock()]
        mock_metadata.return_value = MagicMock()
        mock_create_block.return_value = [MagicMock(), MagicMock()]  # Mock des éléments de l'exercice
        mock_footer.return_value = MagicMock()
        
        # Act
        result = generate_exercises_pdf(sample_exercise_list)
        
        # Assert
        assert isinstance(result, BytesIO)
        # Vérifier que create_exercise_block a été appelé pour chaque exercice
        assert mock_create_block.call_count == len(sample_exercise_list.exercises)

    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.logger')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_header')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_metadata')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_exercise_block')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_footer')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.ModernPDFGenerator')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.SimpleDocTemplate')
    def test_generate_exercises_pdf_logging(self, mock_simple_doc, mock_generator, mock_footer, mock_exercise_block, mock_metadata, mock_header, mock_logger, sample_exercise_list):
        """Test des logs de génération PDF"""
        # Arrange
        mock_doc_instance = MagicMock()
        mock_simple_doc.return_value = mock_doc_instance
        mock_generator_instance = MagicMock()
        mock_generator.return_value = mock_generator_instance
        
        # Mock les fonctions de création d'éléments
        mock_header.return_value = [MagicMock()]
        mock_metadata.return_value = MagicMock()
        mock_exercise_block.return_value = [MagicMock(), MagicMock()]
        mock_footer.return_value = MagicMock()
        
        # Act
        result = generate_exercises_pdf(sample_exercise_list)
        
        # Assert
        mock_logger.info.assert_called()
        # Vérifier qu'il y a eu au moins un log d'information
        assert mock_logger.info.call_count >= 1

    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_header')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_metadata')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_exercise_block')
    @patch('app.infrastructure.pdf.generator.exercises_generator_pdf.create_footer')
    def test_generate_exercises_pdf_buffer_positioning(self, mock_footer, mock_exercise_block, mock_metadata, mock_header, sample_exercise_list):
        """Test que le buffer est bien positionné au début"""
        # Act
        with patch('app.infrastructure.pdf.generator.exercises_generator_pdf.ModernPDFGenerator'):
            with patch('app.infrastructure.pdf.generator.exercises_generator_pdf.SimpleDocTemplate') as mock_simple_doc:
                mock_doc_instance = MagicMock()
                mock_simple_doc.return_value = mock_doc_instance
                
                # Mock les fonctions de création d'éléments
                mock_header.return_value = [MagicMock()]
                mock_metadata.return_value = MagicMock()
                mock_exercise_block.return_value = [MagicMock(), MagicMock()]
                mock_footer.return_value = MagicMock()
                
                result = generate_exercises_pdf(sample_exercise_list)
        
        # Assert
        assert isinstance(result, BytesIO)
        assert result.tell() == 0  # Le buffer doit être au début pour la lecture

class TestPdfServiceIntegration:
    """Tests d'intégration pour les services PDF"""

    def test_pdf_workflow_consistency(self, sample_pdf_bytes):
        """Test de cohérence du workflow PDF"""
        # Ce test vérifie que les fonctions PDF utilisent les mêmes paramètres
        with patch('app.infrastructure.pdf.pdf_service.fitz.open') as mock_fitz_open:
            mock_doc = MagicMock()
            mock_page = MagicMock()
            mock_page.get_text.return_value = "Test content"
            mock_doc.__iter__.return_value = [mock_page]
            mock_doc.close = MagicMock()
            mock_fitz_open.return_value = mock_doc
            
            # Act
            result = extract_text_from_pdf(sample_pdf_bytes)
            
            # Assert
            assert "Test content" in result
            mock_fitz_open.assert_called_with(stream=sample_pdf_bytes, filetype="pdf")

    def test_error_handling_consistency(self, sample_pdf_bytes):
        """Test de cohérence de gestion d'erreurs"""
        with patch('app.infrastructure.pdf.pdf_service.fitz.open') as mock_fitz_open:
            mock_fitz_open.side_effect = Exception("Consistent error")
            
            with pytest.raises(Exception) as exc_info:
                extract_text_from_pdf(sample_pdf_bytes)
            
            assert "Consistent error" in str(exc_info.value)
