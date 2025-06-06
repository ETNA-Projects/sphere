import pytest
from unittest.mock import Mock, patch, MagicMock
from datetime import datetime
from io import BytesIO
from reportlab.platypus import Paragraph, Spacer, HRFlowable

from app.infrastructure.pdf.generator.utils import (
    create_header,
    create_metadata,
    create_footer,
    format_mathematical_text,
    create_simple_fallback_pdf
)

@pytest.fixture
def mock_generator():
    """Mock du ModernPDFGenerator pour les tests"""
    generator = MagicMock()
    generator.header_style = MagicMock()
    generator.metadata_style = MagicMock()
    generator.colors = {
        'accent': '#3498db',
        'primary': '#2c3e50'
    }
    return generator

class TestCreateHeader:
    """Tests pour create_header"""

    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    @patch('app.infrastructure.pdf.generator.utils.HRFlowable')
    def test_create_header_success(self, mock_hr_flowable, mock_paragraph, mock_generator):
        """Test de création d'en-tête réussie"""
        # Arrange
        mock_paragraph_instance = MagicMock()
        mock_paragraph.return_value = mock_paragraph_instance
        mock_hr_instance = MagicMock()
        mock_hr_flowable.return_value = mock_hr_instance
        
        # Act
        result = create_header(mock_generator, "Test Title")
        
        # Assert
        assert isinstance(result, list)
        assert len(result) == 2  # Paragraph + HRFlowable
        mock_paragraph.assert_called_once_with("Test Title", mock_generator.header_style)
        mock_hr_flowable.assert_called_once()

    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    @patch('app.infrastructure.pdf.generator.utils.HRFlowable')
    def test_create_header_default_title(self, mock_hr_flowable, mock_paragraph, mock_generator):
        """Test avec titre par défaut"""
        # Arrange
        mock_paragraph.return_value = MagicMock()
        mock_hr_flowable.return_value = MagicMock()
        
        # Act
        result = create_header(mock_generator)
        
        # Assert
        assert isinstance(result, list)
        mock_paragraph.assert_called_once_with("📚 Document PDF", mock_generator.header_style)

    @patch('app.infrastructure.pdf.generator.utils.logger')
    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    @patch('app.infrastructure.pdf.generator.utils.HRFlowable')
    @patch('app.infrastructure.pdf.generator.utils.Spacer')
    def test_create_header_hr_flowable_error_fallback(
        self, mock_spacer, mock_hr_flowable, mock_paragraph, mock_logger, mock_generator
    ):
        """Test de fallback en cas d'erreur avec HRFlowable"""
        # Arrange
        mock_paragraph.return_value = MagicMock()
        mock_hr_flowable.side_effect = Exception("HRFlowable error")
        mock_spacer_instance = MagicMock()
        mock_spacer.return_value = mock_spacer_instance
        
        # Act
        result = create_header(mock_generator, "Test Title")
        
        # Assert
        assert isinstance(result, list)
        assert len(result) == 2  # Paragraph + Spacer (fallback)
        mock_logger.warning.assert_called()
        mock_spacer.assert_called_once()

    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    @patch('app.infrastructure.pdf.generator.utils.HRFlowable')
    def test_create_header_hr_flowable_parameters(self, mock_hr_flowable, mock_paragraph, mock_generator):
        """Test des paramètres HRFlowable"""
        # Arrange
        mock_paragraph.return_value = MagicMock()
        mock_hr_instance = MagicMock()
        mock_hr_flowable.return_value = mock_hr_instance
        
        # Act
        create_header(mock_generator, "Test Title")
        
        # Assert
        mock_hr_flowable.assert_called_once()
        # Vérifier les paramètres principaux
        call_args = mock_hr_flowable.call_args
        assert call_args[1]['width'] == "100%"
        assert call_args[1]['thickness'] == 1
        assert call_args[1]['color'] == mock_generator.colors['accent']
        # Les valeurs de spacing peuvent varier selon l'unité mm
        assert 'spaceBefore' in call_args[1]
        assert 'spaceAfter' in call_args[1]

class TestCreateMetadata:
    """Tests pour create_metadata"""

    @patch('app.infrastructure.pdf.generator.utils.datetime')
    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    def test_create_metadata_success(self, mock_paragraph, mock_datetime, mock_generator):
        """Test de création de métadonnées réussie"""
        # Arrange
        mock_datetime.utcnow.return_value.strftime.return_value = "01/01/2024 à 12:00 UTC"
        mock_paragraph_instance = MagicMock()
        mock_paragraph.return_value = mock_paragraph_instance
        
        # Act
        result = create_metadata(mock_generator, 5)
        
        # Assert
        assert isinstance(result, Paragraph) or result == mock_paragraph_instance
        mock_paragraph.assert_called_once()
        # Vérifier le format du texte
        call_args = mock_paragraph.call_args[0][0]
        assert "01/01/2024 à 12:00 UTC" in call_args
        assert "5 éléments" in call_args
        assert "Format A4" in call_args

    @patch('app.infrastructure.pdf.generator.utils.datetime')
    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    def test_create_metadata_custom_label(self, mock_paragraph, mock_datetime, mock_generator):
        """Test avec label personnalisé"""
        # Arrange
        mock_datetime.utcnow.return_value.strftime.return_value = "01/01/2024 à 12:00 UTC"
        mock_paragraph.return_value = MagicMock()
        
        # Act
        result = create_metadata(mock_generator, 3, "questions")
        
        # Assert
        call_args = mock_paragraph.call_args[0][0]
        assert "3 questions" in call_args

    @patch('app.infrastructure.pdf.generator.utils.datetime')
    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    def test_create_metadata_datetime_format(self, mock_paragraph, mock_datetime, mock_generator):
        """Test du format de date/heure"""
        # Arrange
        mock_dt = MagicMock()
        mock_datetime.utcnow.return_value = mock_dt
        mock_dt.strftime.return_value = "15/06/2024 à 14:30 UTC"
        mock_paragraph.return_value = MagicMock()
        
        # Act
        create_metadata(mock_generator, 2)
        
        # Assert
        mock_dt.strftime.assert_called_once_with("%d/%m/%Y à %H:%M UTC")

class TestCreateFooter:
    """Tests pour create_footer"""

    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    def test_create_footer_success(self, mock_paragraph, mock_generator):
        """Test de création de pied de page réussi"""
        # Arrange
        mock_paragraph_instance = MagicMock()
        mock_paragraph.return_value = mock_paragraph_instance
        
        # Act
        result = create_footer(mock_generator)
        
        # Assert
        assert isinstance(result, Paragraph) or result == mock_paragraph_instance
        mock_paragraph.assert_called_once_with(
            "✨ Document généré par Sphere IA", 
            mock_generator.metadata_style
        )

class TestFormatMathematicalText:
    """Tests pour format_mathematical_text"""

    def test_format_mathematical_text_basic_replacements(self):
        """Test des remplacements de base"""
        # Arrange
        text = "La fonction f définie sur R par f(x) = 0"
        
        # Act
        result = format_mathematical_text(text)
        
        # Assert
        assert "<i>f</i>" in result
        assert "<b>ℝ</b>" in result
        assert "<b>0</b>" in result
        # Le 'x' n'est remplacé que s'il y a des espaces autour, dans ce cas il n'y en a pas
        # Le texte original était "f(x)" donc pas d'espaces autour du x

    def test_format_mathematical_text_multiple_variables(self):
        """Test avec plusieurs variables"""
        # Arrange
        text = "Les fonctions f et x dans R"
        
        # Act
        result = format_mathematical_text(text)
        
        # Assert
        assert result.count("<i>f</i>") == 1
        assert result.count("<i>x</i>") == 1
        assert "<b>ℝ</b>" in result

    def test_format_mathematical_text_dans_r_replacement(self):
        """Test du remplacement spécifique 'dans R'"""
        # Arrange
        text = "fonction définie dans R"
        
        # Act
        result = format_mathematical_text(text)
        
        # Assert
        assert "dans <b>ℝ</b>" in result

    def test_format_mathematical_text_equals_zero(self):
        """Test du remplacement '= 0'"""
        # Arrange
        text = "résoudre f(x) = 0"
        
        # Act
        result = format_mathematical_text(text)
        
        # Assert
        assert " = <b>0</b>" in result

    def test_format_mathematical_text_empty_string(self):
        """Test avec chaîne vide"""
        # Act
        result = format_mathematical_text("")
        
        # Assert
        assert result == ""

    def test_format_mathematical_text_none_input(self):
        """Test avec entrée None"""
        # Act
        result = format_mathematical_text(None)
        
        # Assert
        assert result == ""

    def test_format_mathematical_text_no_mathematical_content(self):
        """Test avec texte sans contenu mathématique"""
        # Arrange
        text = "Ceci est un texte normal sans maths"
        
        # Act
        result = format_mathematical_text(text)
        
        # Assert
        assert result == text  # Aucun changement

    @patch('app.infrastructure.pdf.generator.utils.logger')
    def test_format_mathematical_text_exception_handling(self, mock_logger):
        """Test de gestion d'exception"""
        # Nous ne pouvons pas facilement provoquer une exception dans cette fonction simple,
        # mais nous pouvons tester qu'elle gère les cas limites
        
        # Arrange
        complex_text = "f" * 1000 + " x " + "R" * 100
        
        # Act
        result = format_mathematical_text(complex_text)
        
        # Assert
        assert isinstance(result, str)
        assert len(result) > 0

class TestCreateSimpleFallbackPdf:
    """Tests pour create_simple_fallback_pdf"""

    @patch('app.infrastructure.pdf.generator.utils.SimpleDocTemplate')
    @patch('app.infrastructure.pdf.generator.utils.getSampleStyleSheet')
    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    def test_create_simple_fallback_pdf_success(
        self, mock_paragraph, mock_get_styles, mock_simple_doc
    ):
        """Test de création PDF de fallback réussie"""
        # Arrange
        items = [
            {"title": "Item 1", "content": "Content 1"},
            {"title": "Item 2", "content": "Content 2"}
        ]
        mock_styles = {
            'Title': MagicMock(),
            'Heading2': MagicMock(),
            'Normal': MagicMock()
        }
        mock_get_styles.return_value = mock_styles
        mock_doc_instance = MagicMock()
        mock_simple_doc.return_value = mock_doc_instance
        mock_paragraph.return_value = MagicMock()
        
        # Act
        result = create_simple_fallback_pdf(
            items=items,
            title_key="title",
            content_key="content",
            title="Test Document"
        )
        
        # Assert
        assert isinstance(result, BytesIO)
        mock_simple_doc.assert_called_once()
        mock_doc_instance.build.assert_called_once()
        assert result.tell() == 0  # Buffer au début

    @patch('app.infrastructure.pdf.generator.utils.SimpleDocTemplate')
    @patch('app.infrastructure.pdf.generator.utils.getSampleStyleSheet')
    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    def test_create_simple_fallback_pdf_custom_keys(
        self, mock_paragraph, mock_get_styles, mock_simple_doc
    ):
        """Test avec clés personnalisées"""
        # Arrange
        items = [
            {"name": "Exercise 1", "description": "Description 1"},
            {"name": "Exercise 2", "description": "Description 2"}
        ]
        mock_styles = {
            'Title': MagicMock(),
            'Heading2': MagicMock(),
            'Normal': MagicMock()
        }
        mock_get_styles.return_value = mock_styles
        mock_doc_instance = MagicMock()
        mock_simple_doc.return_value = mock_doc_instance
        mock_paragraph.return_value = MagicMock()
        
        # Act
        result = create_simple_fallback_pdf(
            items=items,
            title_key="name",
            content_key="description",
            fallback_label="Exercise"
        )
        
        # Assert
        assert isinstance(result, BytesIO)
        # Vérifier que les paragraphes ont été créés avec les bonnes clés
        paragraph_calls = [call.args[0] for call in mock_paragraph.call_args_list]
        assert any("Exercise 1" in call for call in paragraph_calls)
        assert any("Exercise 2" in call for call in paragraph_calls)

    @patch('app.infrastructure.pdf.generator.utils.SimpleDocTemplate')
    @patch('app.infrastructure.pdf.generator.utils.getSampleStyleSheet')
    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    def test_create_simple_fallback_pdf_missing_keys(
        self, mock_paragraph, mock_get_styles, mock_simple_doc
    ):
        """Test avec clés manquantes dans les items"""
        # Arrange
        items = [
            {"title": "Item 1"},  # Manque content
            {"content": "Content 2"}  # Manque title
        ]
        mock_styles = {
            'Title': MagicMock(),
            'Heading2': MagicMock(),
            'Normal': MagicMock()
        }
        mock_get_styles.return_value = mock_styles
        mock_doc_instance = MagicMock()
        mock_simple_doc.return_value = mock_doc_instance
        mock_paragraph.return_value = MagicMock()
        
        # Act
        result = create_simple_fallback_pdf(
            items=items,
            title_key="title",
            content_key="content",
            fallback_label="Item"
        )
        
        # Assert
        assert isinstance(result, BytesIO)
        # Vérifier que les labels de fallback ont été utilisés
        paragraph_calls = [call.args[0] for call in mock_paragraph.call_args_list]
        assert any("Item 2" in call for call in paragraph_calls)  # Fallback pour item sans titre

    @patch('app.infrastructure.pdf.generator.utils.SimpleDocTemplate')
    @patch('app.infrastructure.pdf.generator.utils.getSampleStyleSheet')
    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    def test_create_simple_fallback_pdf_empty_items(
        self, mock_paragraph, mock_get_styles, mock_simple_doc
    ):
        """Test avec liste vide"""
        # Arrange
        items = []
        mock_styles = {
            'Title': MagicMock(),
            'Heading2': MagicMock(),
            'Normal': MagicMock()
        }
        mock_get_styles.return_value = mock_styles
        mock_doc_instance = MagicMock()
        mock_simple_doc.return_value = mock_doc_instance
        mock_paragraph.return_value = MagicMock()
        
        # Act
        result = create_simple_fallback_pdf(items=items)
        
        # Assert
        assert isinstance(result, BytesIO)
        # Seul le titre devrait être présent
        assert mock_paragraph.call_count >= 1

    @patch('app.infrastructure.pdf.generator.utils.logger')
    @patch('app.infrastructure.pdf.generator.utils.SimpleDocTemplate')
    @patch('app.infrastructure.pdf.generator.utils.getSampleStyleSheet')
    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    def test_create_simple_fallback_pdf_exception_fallback(
        self, mock_paragraph, mock_get_styles, mock_simple_doc, mock_logger
    ):
        # Arrange
        items = [{"title": "Item 1", "content": "Content 1"}]
        mock_doc_instance = MagicMock()
        mock_doc_instance.build.return_value = None
        mock_simple_doc.side_effect = [Exception("PDF creation error"), mock_doc_instance]
        mock_get_styles.return_value = {'Title': MagicMock()}
        mock_paragraph.return_value = MagicMock()

                # Act
        result = create_simple_fallback_pdf(items=items)
        
        # Assert
        assert isinstance(result, BytesIO)
        mock_logger.error.assert_called()
        assert mock_simple_doc.call_count >= 2  # deux appels
        assert mock_doc_instance.build.called


    @patch('app.infrastructure.pdf.generator.utils.SimpleDocTemplate')
    @patch('app.infrastructure.pdf.generator.utils.getSampleStyleSheet')
    @patch('app.infrastructure.pdf.generator.utils.Paragraph')
    @patch('app.infrastructure.pdf.generator.utils.logger')
    def test_create_simple_fallback_pdf_logging_info(
        self, mock_logger, mock_paragraph, mock_get_styles, mock_simple_doc
    ):
        """Test des logs d'information"""
        # Arrange
        items = [{"title": "Item 1", "content": "Content 1"}]
        mock_styles = {'Title': MagicMock(), 'Heading2': MagicMock(), 'Normal': MagicMock()}
        mock_get_styles.return_value = mock_styles
        mock_doc_instance = MagicMock()
        mock_simple_doc.return_value = mock_doc_instance
        mock_paragraph.return_value = MagicMock()
        
        # Act
        result = create_simple_fallback_pdf(items=items)
        
        # Assert
        mock_logger.info.assert_called()
        info_calls = [call.args[0] for call in mock_logger.info.call_args_list]
        creation_logged = any("Création du PDF de secours" in call for call in info_calls)
        success_logged = any("PDF de secours généré" in call for call in info_calls)
        assert creation_logged
        assert success_logged

class TestUtilsIntegration:
    """Tests d'intégration pour les utilitaires PDF"""

    def test_all_utils_with_mock_generator(self, mock_generator):
        """Test d'intégration de tous les utilitaires ensemble"""
        # Act & Assert - Toutes les fonctions devraient fonctionner ensemble
        with patch('app.infrastructure.pdf.generator.utils.Paragraph') as mock_paragraph:
            with patch('app.infrastructure.pdf.generator.utils.HRFlowable') as mock_hr:
                mock_paragraph.return_value = MagicMock()
                mock_hr.return_value = MagicMock()
                
                # Test header
                header = create_header(mock_generator, "Test Title")
                assert isinstance(header, list)
                
                # Test metadata
                metadata = create_metadata(mock_generator, 5)
                assert metadata is not None
                
                # Test footer
                footer = create_footer(mock_generator)
                assert footer is not None
                
                # Test mathematical formatting - utiliser un texte avec espaces autour de x
                formatted = format_mathematical_text("La fonction f avec x dans R")
                # Vérifier au moins qu'un formatage a eu lieu
                assert "<" in formatted  # Au minimum, il y a du HTML