import pytest
from unittest.mock import Mock, patch, AsyncMock, MagicMock
from fastapi import UploadFile, HTTPException
from io import BytesIO

from app.infrastructure.file.file_service import extract_text_from_file, extract_text_from_pdf_bytes

@pytest.fixture
def mock_upload_file():
    from unittest.mock import Mock, AsyncMock
    from fastapi import UploadFile
    mock_file = Mock(spec=UploadFile)
    mock_file.filename = "test.pdf"
    mock_file.content_type = "application/pdf"
    mock_file.read = AsyncMock()
    return mock_file

@pytest.fixture
def sample_pdf_bytes():
    """Bytes PDF d'exemple"""
    return b"fake pdf content"

@pytest.fixture
def large_pdf_bytes():
    """Bytes PDF trop volumineux pour les tests"""
    return b"x" * (100 * 1024 * 1024 + 1)  # Plus de 100MB pour dépasser MAX_FILE_SIZE

class TestExtractTextFromFile:
    """Tests pour extract_text_from_file"""

    @patch('app.infrastructure.file.file_service.extract_text_from_pdf_bytes')
    @pytest.mark.asyncio
    async def test_extract_text_from_file_success(self, mock_extract_pdf, mock_upload_file, sample_pdf_bytes):
        """Test d'extraction de texte réussie"""
        # Arrange
        mock_upload_file.read.return_value = sample_pdf_bytes
        mock_extract_pdf.return_value = "Extracted text from PDF"
        
        # Act
        result = await extract_text_from_file(mock_upload_file)
        
        # Assert
        assert result == "Extracted text from PDF"
        mock_upload_file.read.assert_called_once()
        mock_extract_pdf.assert_called_once_with(sample_pdf_bytes)

    @patch('app.infrastructure.file.file_service.extract_text_from_pdf_bytes')
    @pytest.mark.asyncio
    async def test_extract_text_from_file_too_large(self, mock_extract_pdf, mock_upload_file, large_pdf_bytes):
        """Test d'erreur avec fichier trop volumineux"""
        # Arrange
        mock_upload_file.read.return_value = large_pdf_bytes
        
        # Act & Assert
        with pytest.raises(HTTPException) as exc_info:
            await extract_text_from_file(mock_upload_file)
        
        assert exc_info.value.status_code == 400
        assert "Fichier trop volumineux" in str(exc_info.value.detail)
        # Ne devrait pas appeler extract_text_from_pdf_bytes car le fichier est trop gros
        mock_extract_pdf.assert_not_called()

        
    @pytest.mark.asyncio
    async def test_extract_text_from_file_read_error(self, mock_upload_file):
        """Test d'erreur lors de la lecture du fichier"""
        # Arrange
        mock_upload_file.read.side_effect = Exception("Erreur de lecture")
        
        # Act & Assert
        with pytest.raises(Exception) as exc_info:
            await extract_text_from_file(mock_upload_file)
        
        assert "Erreur de lecture" in str(exc_info.value)

    @patch('app.infrastructure.file.file_service.extract_text_from_pdf_bytes')
    @pytest.mark.asyncio
    async def test_extract_text_from_file_empty_content(self, mock_extract_pdf, mock_upload_file):
        """Test avec fichier vide"""
        # Arrange
        mock_upload_file.read.return_value = b""
        mock_extract_pdf.return_value = ""
        
        # Act
        result = await extract_text_from_file(mock_upload_file)
        
        # Assert
        assert result == ""
        mock_extract_pdf.assert_called_once_with(b"")

class TestExtractTextFromPdfBytes:
    """Tests pour extract_text_from_pdf_bytes"""

    @patch('app.infrastructure.file.file_service.fitz.open')
    def test_extract_text_from_pdf_bytes_success(self, mock_fitz_open, sample_pdf_bytes):
        """Test d'extraction de texte PDF réussie"""
        # Arrange
        mock_doc = MagicMock()
        mock_page1 = MagicMock()
        mock_page2 = MagicMock()
        mock_page1.get_text.return_value = "Page 1 text content"
        mock_page2.get_text.return_value = "Page 2 text content"
        mock_doc.__iter__.return_value = [mock_page1, mock_page2]
        mock_doc.__enter__.return_value = mock_doc
        mock_doc.__exit__.return_value = None
        mock_fitz_open.return_value = mock_doc
        
        # Act
        result = extract_text_from_pdf_bytes(sample_pdf_bytes)
        
        # Assert
        assert result == "Page 1 text contentPage 2 text content"
        mock_fitz_open.assert_called_once_with(stream=sample_pdf_bytes, filetype="pdf")
        mock_page1.get_text.assert_called_once()
        mock_page2.get_text.assert_called_once()

    @patch('app.infrastructure.file.file_service.fitz.open')
    def test_extract_text_from_pdf_bytes_single_page(self, mock_fitz_open, sample_pdf_bytes):
        """Test avec PDF d'une seule page"""
        # Arrange
        mock_doc = MagicMock()
        mock_page = MagicMock()
        mock_page.get_text.return_value = "Single page content"
        mock_doc.__iter__.return_value = [mock_page]
        mock_doc.__enter__.return_value = mock_doc
        mock_doc.__exit__.return_value = None
        mock_fitz_open.return_value = mock_doc
        
        # Act
        result = extract_text_from_pdf_bytes(sample_pdf_bytes)
        
        # Assert
        assert result == "Single page content"
        mock_page.get_text.assert_called_once()

    @patch('app.infrastructure.file.file_service.fitz.open')
    def test_extract_text_from_pdf_bytes_empty_pages(self, mock_fitz_open, sample_pdf_bytes):
        """Test avec pages vides"""
        # Arrange
        mock_doc = MagicMock()
        mock_page1 = MagicMock()
        mock_page2 = MagicMock()
        mock_page1.get_text.return_value = ""
        mock_page2.get_text.return_value = ""
        mock_doc.__iter__.return_value = [mock_page1, mock_page2]
        mock_doc.__enter__.return_value = mock_doc
        mock_doc.__exit__.return_value = None
        mock_fitz_open.return_value = mock_doc
        
        # Act
        result = extract_text_from_pdf_bytes(sample_pdf_bytes)
        
        # Assert
        assert result == ""

    @patch('app.infrastructure.file.file_service.fitz.open')
    def test_extract_text_from_pdf_bytes_no_pages(self, mock_fitz_open, sample_pdf_bytes):
        """Test avec PDF sans pages"""
        # Arrange
        mock_doc = MagicMock()
        mock_doc.__iter__.return_value = []
        mock_doc.__enter__.return_value = mock_doc
        mock_doc.__exit__.return_value = None
        mock_fitz_open.return_value = mock_doc
        
        # Act
        result = extract_text_from_pdf_bytes(sample_pdf_bytes)
        
        # Assert
        assert result == ""

    @patch('app.infrastructure.file.file_service.fitz.open')
    def test_extract_text_from_pdf_bytes_with_special_characters(self, mock_fitz_open, sample_pdf_bytes):
        """Test avec caractères spéciaux"""
        # Arrange
        mock_doc = MagicMock()
        mock_page = MagicMock()
        mock_page.get_text.return_value = "Texte avec caractères spéciaux: éàù, ñ, ç, €, £"
        mock_doc.__iter__.return_value = [mock_page]
        mock_doc.__enter__.return_value = mock_doc
        mock_doc.__exit__.return_value = None
        mock_fitz_open.return_value = mock_doc
        
        # Act
        result = extract_text_from_pdf_bytes(sample_pdf_bytes)
        
        # Assert
        assert "éàù" in result
        assert "€" in result
        assert "ñ" in result

    @patch('app.infrastructure.file.file_service.fitz.open')
    def test_extract_text_from_pdf_bytes_with_newlines(self, mock_fitz_open, sample_pdf_bytes):
        """Test avec sauts de ligne"""
        # Arrange
        mock_doc = MagicMock()
        mock_page = MagicMock()
        mock_page.get_text.return_value = "Ligne 1\nLigne 2\n\nLigne 4"
        mock_doc.__iter__.return_value = [mock_page]
        mock_doc.__enter__.return_value = mock_doc
        mock_doc.__exit__.return_value = None
        mock_fitz_open.return_value = mock_doc
        
        # Act
        result = extract_text_from_pdf_bytes(sample_pdf_bytes)
        
        # Assert
        assert "Ligne 1\nLigne 2\n\nLigne 4" == result

    @patch('app.infrastructure.file.file_service.fitz.open')
    def test_extract_text_from_pdf_bytes_fitz_error(self, mock_fitz_open, sample_pdf_bytes):
        """Test d'erreur PyMuPDF"""
        # Arrange
        mock_fitz_open.side_effect = Exception("PyMuPDF error")
        
        # Act & Assert
        with pytest.raises(Exception) as exc_info:
            extract_text_from_pdf_bytes(sample_pdf_bytes)
        
        assert "PyMuPDF error" in str(exc_info.value)

    @patch('app.infrastructure.file.file_service.fitz.open')
    def test_extract_text_from_pdf_bytes_corrupted_pdf(self, mock_fitz_open, sample_pdf_bytes):
        """Test avec PDF corrompu"""
        # Arrange
        mock_fitz_open.side_effect = Exception("Document appears to be damaged")
        
        # Act & Assert
        with pytest.raises(Exception) as exc_info:
            extract_text_from_pdf_bytes(sample_pdf_bytes)
        
        assert "Document appears to be damaged" in str(exc_info.value)

    def test_extract_text_from_pdf_bytes_empty_input(self):
        """Test avec entrée vide"""
        # Act & Assert
        with pytest.raises(Exception):
            extract_text_from_pdf_bytes(b"")

    @patch('app.infrastructure.file.file_service.fitz.open')
    def test_extract_text_from_pdf_bytes_large_content(self, mock_fitz_open, sample_pdf_bytes):
        """Test avec contenu très volumineux"""
        # Arrange
        mock_doc = MagicMock()
        mock_page = MagicMock()
        large_text = "Lorem ipsum " * 10000  # Texte très long
        mock_page.get_text.return_value = large_text
        mock_doc.__iter__.return_value = [mock_page]
        mock_doc.__enter__.return_value = mock_doc
        mock_doc.__exit__.return_value = None
        mock_fitz_open.return_value = mock_doc
        
        # Act
        result = extract_text_from_pdf_bytes(sample_pdf_bytes)
        
        # Assert
        assert len(result) == len(large_text)
        assert result == large_text
