import pytest
from app.domain.resume.entities import Resume

class TestResume:
    """Tests pour l'entité Resume"""

    def test_resume_creation(self):
        """Test de création d'un résumé"""
        # Arrange & Act
        resume = Resume(summary="Ceci est un résumé du document analysé.")
        
        # Assert
        assert resume.summary == "Ceci est un résumé du document analysé."

    def test_resume_equality(self):
        """Test d'égalité entre résumés"""
        # Arrange
        resume1 = Resume(summary="Résumé identique")
        resume2 = Resume(summary="Résumé identique")
        resume3 = Resume(summary="Résumé différent")
        
        # Act & Assert
        assert resume1 == resume2
        assert resume1 != resume3

    def test_resume_string_representation(self):
        """Test de la représentation string d'un résumé"""
        # Arrange
        resume = Resume(summary="Résumé de test pour la représentation")
        
        # Act
        result = str(resume)
        
        # Assert
        assert "Résumé de test pour la représentation" in result

    def test_resume_with_empty_summary(self):
        """Test avec un résumé vide"""
        # Arrange & Act
        resume = Resume(summary="")
        
        # Assert
        assert resume.summary == ""

    def test_resume_with_long_summary(self):
        """Test avec un résumé très long"""
        # Arrange
        long_summary = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " * 100
        
        # Act
        resume = Resume(summary=long_summary)
        
        # Assert
        assert resume.summary == long_summary
        assert len(resume.summary) > 1000

    def test_resume_with_special_characters(self):
        """Test avec des caractères spéciaux dans le résumé"""
        # Arrange & Act
        resume = Resume(
            summary="Résumé avec caractères spéciaux : éàù, ñ, ç, €, £, @, #, %, &, *"
        )
        
        # Assert
        assert "éàù" in resume.summary
        assert "ñ" in resume.summary
        assert "€" in resume.summary

    def test_resume_with_newlines(self):
        """Test avec des sauts de ligne dans le résumé"""
        # Arrange & Act
        resume = Resume(
            summary="Première ligne\nDeuxième ligne\n\nQuatrième ligne"
        )
        
        # Assert
        assert "\n" in resume.summary
        assert "Première ligne" in resume.summary
        assert "Quatrième ligne" in resume.summary

    def test_resume_with_markdown_style_text(self):
        """Test avec du texte style markdown"""
        # Arrange & Act
        resume = Resume(
            summary="# Titre principal\n\n## Sous-titre\n\n- Point 1\n- Point 2\n\n**Texte en gras**"
        )
        
        # Assert
        assert "# Titre principal" in resume.summary
        assert "**Texte en gras**" in resume.summary
        assert "- Point 1" in resume.summary

    def test_resume_with_numeric_content(self):
        """Test avec du contenu numérique"""
        # Arrange & Act
        resume = Resume(
            summary="Le document contient 42 pages, 1,234 mots et 5.67% d'erreurs."
        )
        
        # Assert
        assert "42 pages" in resume.summary
        assert "1,234 mots" in resume.summary
        assert "5.67%" in resume.summary

    def test_resume_immutability_concept(self):
        """Test du concept d'immutabilité (dataclass frozen)"""
        # Arrange
        resume = Resume(summary="Résumé original")
        original_summary = resume.summary
        
        # Act - tentative de modification (cela devrait fonctionner car pas de frozen=True)
        resume.summary = "Résumé modifié"
        
        # Assert
        assert resume.summary == "Résumé modifié"
        assert resume.summary != original_summary
