import pytest
from unittest.mock import Mock

from app.mappers.resume_mapper import entity_to_schema, schema_to_entity
from app.domain.resume.entities import Resume
from app.schemas.resume import ResumeSchema


class TestResumeMapper:
    """Tests pour le mapper de résumé."""

    def test_entity_to_schema_simple_resume(self):
        """Test de conversion d'une entité Resume simple vers un schéma."""
        # Arrange
        entity = Resume(
            summary="Ceci est un résumé simple du document analysé."
        )
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert isinstance(result, ResumeSchema)
        assert result.summary == "Ceci est un résumé simple du document analysé."

    def test_entity_to_schema_long_summary(self):
        """Test de conversion avec un résumé très long."""
        # Arrange
        long_summary = (
            "Ce document traite de nombreux sujets complexes incluant des analyses "
            "approfondies, des données statistiques détaillées, et des conclusions "
            "importantes pour la compréhension du domaine d'étude. " * 50
        )
        entity = Resume(summary=long_summary)
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert isinstance(result, ResumeSchema)
        assert result.summary == long_summary
        assert len(result.summary) > 1000

    def test_entity_to_schema_empty_summary(self):
        """Test de conversion avec un résumé vide."""
        # Arrange
        entity = Resume(summary="")
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert isinstance(result, ResumeSchema)
        assert result.summary == ""

    def test_entity_to_schema_with_special_characters(self):
        """Test de conversion avec des caractères spéciaux."""
        # Arrange
        summary_with_special_chars = (
            "Résumé contenant des caractères spéciaux : é, à, ç, ê, ü, ñ. "
            "Symboles mathématiques : ∞, π, α, β, γ. "
            "Emojis : 📚 📊 📈 💡. "
            "Ponctuation : « guillemets », —tirets—, …ellipses…"
        )
        entity = Resume(summary=summary_with_special_chars)
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert isinstance(result, ResumeSchema)
        assert result.summary == summary_with_special_chars
        assert "é" in result.summary
        assert "∞" in result.summary
        assert "📚" in result.summary
        assert "«" in result.summary

    def test_entity_to_schema_multiline_summary(self):
        """Test de conversion avec un résumé multi-lignes."""
        # Arrange
        multiline_summary = """Première ligne du résumé.
        
        Deuxième paragraphe avec plus de détails.
        
        Troisième section:
        - Point 1
        - Point 2
        - Point 3
        
        Conclusion finale."""
        entity = Resume(summary=multiline_summary)
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert isinstance(result, ResumeSchema)
        assert result.summary == multiline_summary
        assert "\n" in result.summary

    def test_schema_to_entity_simple_resume(self):
        """Test de conversion d'un schéma ResumeSchema simple vers une entité."""
        # Arrange
        schema = ResumeSchema(
            summary="Résumé converti depuis un schéma."
        )
        
        # Act
        result = schema_to_entity(schema)
        
        # Assert
        assert isinstance(result, Resume)
        assert result.summary == "Résumé converti depuis un schéma."

    def test_schema_to_entity_detailed_summary(self):
        """Test de conversion avec un résumé détaillé."""
        # Arrange
        detailed_summary = (
            "Ce document présente une analyse complète des tendances du marché "
            "technologique pour l'année 2024. Les principales conclusions incluent "
            "une croissance de 15% dans le secteur de l'IA, une adoption massive "
            "des solutions cloud, et l'émergence de nouvelles technologies blockchain."
        )
        schema = ResumeSchema(summary=detailed_summary)
        
        # Act
        result = schema_to_entity(schema)
        
        # Assert
        assert isinstance(result, Resume)
        assert result.summary == detailed_summary

    def test_schema_to_entity_empty_summary(self):
        """Test de conversion avec un résumé vide depuis un schéma."""
        # Arrange
        schema = ResumeSchema(summary="")
        
        # Act
        result = schema_to_entity(schema)
        
        # Assert
        assert isinstance(result, Resume)
        assert result.summary == ""

    def test_schema_to_entity_with_unicode(self):
        """Test de conversion avec des caractères Unicode."""
        # Arrange
        unicode_summary = (
            "Résumé avec Unicode : 中文, العربية, русский, 日本語. "
            "Symboles scientifiques : ∑, ∫, ∂, ∇, ≈, ≠, ≤, ≥. "
            "Caractères spéciaux : ™, ©, ®, °, µ, Ω."
        )
        schema = ResumeSchema(summary=unicode_summary)
        
        # Act
        result = schema_to_entity(schema)
        
        # Assert
        assert isinstance(result, Resume)
        assert result.summary == unicode_summary
        assert "中文" in result.summary
        assert "∑" in result.summary
        assert "™" in result.summary

    def test_bidirectional_conversion_consistency(self):
        """Test de cohérence lors de conversion bidirectionnelle."""
        # Arrange
        original_summary = (
            "Résumé original pour test de cohérence bidirectionnelle. "
            "Ce texte doit rester identique après conversion aller-retour."
        )
        original_entity = Resume(summary=original_summary)
        
        # Act
        schema = entity_to_schema(original_entity)
        converted_back_entity = schema_to_entity(schema)
        
        # Assert
        assert converted_back_entity.summary == original_entity.summary
        assert len(converted_back_entity.summary) == len(original_entity.summary)

    def test_conversion_with_whitespace_preservation(self):
        """Test de préservation des espaces lors de la conversion."""
        # Arrange
        summary_with_spaces = "   Résumé avec espaces   en début et fin   "
        entity = Resume(summary=summary_with_spaces)
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert schema.summary == summary_with_spaces
        assert converted_back.summary == summary_with_spaces
        assert schema.summary.startswith("   ")
        assert schema.summary.endswith("   ")

    def test_conversion_with_html_like_content(self):
        """Test de conversion avec du contenu ressemblant à du HTML."""
        # Arrange
        html_like_summary = (
            "Résumé contenant des <balises> et des &entités; HTML. "
            "Exemple : <strong>texte important</strong> et &copy; 2024."
        )
        entity = Resume(summary=html_like_summary)
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert schema.summary == html_like_summary
        assert converted_back.summary == html_like_summary
        assert "<strong>" in converted_back.summary
        assert "&copy;" in converted_back.summary

    def test_conversion_with_json_like_content(self):
        """Test de conversion avec du contenu ressemblant à du JSON."""
        # Arrange
        json_like_summary = (
            'Résumé avec format JSON : {"titre": "Document", "pages": 10, '
            '"auteur": "Jean Dupont", "valide": true, "notes": null}'
        )
        entity = Resume(summary=json_like_summary)
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert schema.summary == json_like_summary
        assert converted_back.summary == json_like_summary
        assert '{"titre"' in converted_back.summary
        assert '"valide": true' in converted_back.summary

    def test_conversion_with_markdown_content(self):
        """Test de conversion avec du contenu Markdown."""
        # Arrange
        markdown_summary = """# Résumé du Document
        
        ## Section 1
        Ce document contient **plusieurs sections importantes** :
        
        - Point *important* numéro 1
        - Point **crucial** numéro 2
        - Point `technique` numéro 3
        
        > Citation importante du document
        
        [Lien vers référence](https://example.com)
        
        ```python
        code_example = "Hello World"
        ```
        
        ### Conclusion
        Le document est **très complet**."""
        
        entity = Resume(summary=markdown_summary)
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert schema.summary == markdown_summary
        assert converted_back.summary == markdown_summary
        assert "# Résumé" in converted_back.summary
        assert "**plusieurs sections importantes**" in converted_back.summary
        assert "```python" in converted_back.summary

    def test_conversion_with_very_long_summary(self):
        """Test de conversion avec un résumé extrêmement long."""
        # Arrange
        base_text = (
            "Paragraphe de base pour construire un très long résumé. "
            "Ce texte contient des informations importantes et détaillées. "
        )
        very_long_summary = base_text * 1000  # ~100KB de texte
        entity = Resume(summary=very_long_summary)
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert len(schema.summary) > 50000
        assert len(converted_back.summary) > 50000
        assert schema.summary == very_long_summary
        assert converted_back.summary == very_long_summary

    def test_conversion_with_numeric_content(self):
        """Test de conversion avec du contenu numérique."""
        # Arrange
        numeric_summary = (
            "Résumé avec données numériques : 123.456, -789, 1,234,567.89, "
            "Pourcentages : 25%, 100%, 0.5%. "
            "Dates : 01/01/2024, 2024-12-31. "
            "Coordonnées : 48.8566° N, 2.3522° E. "
            "Formules : E=mc², a²+b²=c², y=mx+b."
        )
        entity = Resume(summary=numeric_summary)
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert schema.summary == numeric_summary
        assert converted_back.summary == numeric_summary
        assert "123.456" in converted_back.summary
        assert "E=mc²" in converted_back.summary
        assert "48.8566°" in converted_back.summary

    def test_none_handling(self):
        """Test de gestion des valeurs None (si applicable)."""
        # Note: Les dataclasses et Pydantic ne permettent pas None 
        # pour summary par défaut, mais testons la robustesse
        
        # Arrange & Act & Assert
        # Ce test vérifie que le mapper fonctionne correctement
        # même avec des valeurs minimales
        entity = Resume(summary="Résumé minimal")
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        assert schema.summary is not None
        assert converted_back.summary is not None
        assert isinstance(schema.summary, str)
        assert isinstance(converted_back.summary, str)
