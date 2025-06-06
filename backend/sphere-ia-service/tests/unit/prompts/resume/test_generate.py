import pytest

from app.prompts.resume.generate import build_summary_prompt


class TestResumeGenerate:
    """Tests simples pour la génération de prompts de résumé."""

    def test_build_summary_prompt_french(self):
        """Test de génération de prompt de résumé en français."""
        # Arrange
        text = "Document sur l'intelligence artificielle et ses applications"
        lang = "fr"
        
        # Act
        result = build_summary_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert "assistant IA spécialisé" in result
        assert "compréhension de documents" in result
        assert text in result
        assert "JSON" in result
        assert "summary" in result

    def test_build_summary_prompt_english(self):
        """Test de génération de prompt de résumé en anglais."""
        # Arrange
        text = "Research paper on machine learning algorithms"
        lang = "en"
        
        # Act
        result = build_summary_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert "AI assistant specialized" in result
        assert "understanding documents" in result
        assert text in result
        assert "JSON" in result
        assert "summary" in result

    def test_build_summary_prompt_unsupported_language(self):
        """Test avec une langue non prise en charge."""
        # Arrange
        text = "Documento de prueba"
        lang = "es"
        
        # Act & Assert
        with pytest.raises(ValueError, match="Langue non prise en charge"):
            build_summary_prompt(text, lang)

    def test_build_summary_prompt_empty_text(self):
        """Test avec un texte vide."""
        # Arrange
        text = ""
        lang = "fr"
        
        # Act
        result = build_summary_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert "assistant IA spécialisé" in result
        assert len(result) > 0

    def test_build_summary_prompt_json_structure(self):
        """Test de la présence de la structure JSON attendue."""
        # Arrange
        text = "Article scientifique sur le réchauffement climatique"
        lang = "fr"
        
        # Act
        result = build_summary_prompt(text, lang)
        
        # Assert
        assert '"summary"' in result
        assert "Le résumé ici..." in result
        assert "objet JSON" in result
        assert "structure suivante" in result

    def test_build_summary_prompt_english_structure(self):
        """Test de la structure JSON en anglais."""
        # Arrange
        text = "Technical documentation on cloud computing"
        lang = "en"
        
        # Act
        result = build_summary_prompt(text, lang)
        
        # Assert
        assert '"summary"' in result
        assert "The summary here..." in result
        assert "JSON object" in result
        assert "following structure" in result

    def test_build_summary_prompt_special_characters(self):
        """Test avec des caractères spéciaux."""
        # Arrange
        text = "Étude sur les énergies renouvelables : éolien, solaire, hydraulique"
        lang = "fr"
        
        # Act
        result = build_summary_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert text in result
        assert "énergies" in result
        assert "éolien" in result

    def test_build_summary_prompt_long_content(self):
        """Test avec un contenu très long."""
        # Arrange
        text = "Contenu de document très détaillé " * 100
        lang = "fr"
        
        # Act
        result = build_summary_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert text in result
        assert "assistant IA spécialisé" in result

    def test_build_summary_prompt_multiline_content(self):
        """Test avec un contenu multi-lignes."""
        # Arrange
        text = """Introduction du document
        
        Développement principal
        
        Conclusion et perspectives"""
        lang = "en"
        
        # Act
        result = build_summary_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert "Introduction du document" in result
        assert "AI assistant specialized" in result

    def test_build_summary_prompt_instructions_clarity(self):
        """Test que les instructions sont claires."""
        # Arrange
        text = "Manuel d'utilisation d'un logiciel"
        
        # Act
        result_fr = build_summary_prompt(text, "fr")
        result_en = build_summary_prompt(text, "en")
        
        # Assert
        assert "claire, fidèle et concise" in result_fr
        assert "clearly, accurately, and concisely" in result_en
        assert "en français" in result_fr
        assert "in English" in result_en

    def test_build_summary_prompt_no_extra_content(self):
        """Test que le prompt demande uniquement le JSON."""
        # Arrange
        text = "Rapport annuel d'entreprise"
        lang = "fr"
        
        # Act
        result = build_summary_prompt(text, lang)
        
        # Assert
        assert "Retourne uniquement un objet JSON" in result
        assert "sans texte additionnel" in result
        assert "sans texte additionnel ni balises Markdown" in result

    def test_build_summary_prompt_english_no_extra_content(self):
        """Test que le prompt anglais demande uniquement le JSON."""
        # Arrange
        text = "Corporate annual report"
        lang = "en"
        
        # Act
        result = build_summary_prompt(text, lang)
        
        # Assert
        assert "Return only a JSON object" in result
        assert "without any extra text" in result
        assert "without any extra text or Markdown" in result

    def test_build_summary_prompt_content_integration(self):
        """Test que le contenu est bien intégré dans le prompt."""
        # Arrange
        text = "Guide pratique de jardinage écologique"
        lang = "fr"
        
        # Act
        result = build_summary_prompt(text, lang)
        
        # Assert
        assert f"Contenu :\n{text}" in result
        assert text in result

    def test_build_summary_prompt_escaping(self):
        """Test que les caractères d'échappement JSON sont corrects."""
        # Arrange
        text = "Document avec des guillemets"
        lang = "fr"
        
        # Act
        result = build_summary_prompt(text, lang)
        
        # Assert
        assert '\"summary\"' in result  # Guillemets échappés
        assert text in result
