import pytest

from app.prompts.quiz.generate import build_quiz_prompt


class TestQuizGenerate:
    """Tests simples pour la génération de prompts de quiz."""

    def test_build_quiz_prompt_french(self):
        """Test de génération de prompt de quiz en français."""
        # Arrange
        text = "La photosynthèse est un processus biologique"
        lang = "fr"
        
        # Act
        result = build_quiz_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert "assistant pédagogique" in result
        assert "quiz à choix multiples" in result
        assert text in result
        assert "JSON" in result
        assert "questions" in result

    def test_build_quiz_prompt_english(self):
        """Test de génération de prompt de quiz en anglais."""
        # Arrange
        text = "The water cycle involves evaporation and precipitation"
        lang = "en"
        
        # Act
        result = build_quiz_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert "educational assistant" in result
        assert "multiple-choice quiz" in result
        assert text in result
        assert "JSON" in result
        assert "questions" in result

    def test_build_quiz_prompt_unsupported_language(self):
        """Test avec une langue non supportée."""
        # Arrange
        text = "Contenido de prueba"
        lang = "es"
        
        # Act & Assert
        with pytest.raises(ValueError, match="Langue non supportée"):
            build_quiz_prompt(text, lang)

    def test_build_quiz_prompt_empty_text(self):
        """Test avec un texte vide."""
        # Arrange
        text = ""
        lang = "fr"
        
        # Act
        result = build_quiz_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert "assistant pédagogique" in result
        assert len(result) > 0

    def test_build_quiz_prompt_json_structure(self):
        """Test de la présence de la structure JSON attendue."""
        # Arrange
        text = "Les planètes du système solaire"
        lang = "fr"
        
        # Act
        result = build_quiz_prompt(text, lang)
        
        # Assert
        assert '"questions"' in result
        assert '"question"' in result
        assert '"choices"' in result
        assert '"answer"' in result
        assert "Choix A" in result
        assert "Choix B" in result

    def test_build_quiz_prompt_english_structure(self):
        """Test de la structure JSON en anglais."""
        # Arrange
        text = "Chemical elements and their properties"
        lang = "en"
        
        # Act
        result = build_quiz_prompt(text, lang)
        
        # Assert
        assert '"questions"' in result
        assert '"question"' in result
        assert '"choices"' in result
        assert '"answer"' in result
        assert "Option A" in result
        assert "Option B" in result

    def test_build_quiz_prompt_special_characters(self):
        """Test avec des caractères spéciaux."""
        # Arrange
        text = "Formules chimiques : H₂O, CO₂, NaCl"
        lang = "fr"
        
        # Act
        result = build_quiz_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert text in result
        assert "H₂O" in result
        assert "CO₂" in result

    def test_build_quiz_prompt_long_content(self):
        """Test avec un contenu long."""
        # Arrange
        text = "Contenu éducatif très détaillé " * 50
        lang = "fr"
        
        # Act
        result = build_quiz_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert text in result
        assert "assistant pédagogique" in result

    def test_build_quiz_prompt_multiline_content(self):
        """Test avec un contenu multi-lignes."""
        # Arrange
        text = """Première partie du cours
        
        Deuxième section importante
        
        Conclusion du chapitre"""
        lang = "en"
        
        # Act
        result = build_quiz_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert "Première partie" in result
        assert "educational assistant" in result

    def test_build_quiz_prompt_instructions_clarity(self):
        """Test que les instructions sont claires."""
        # Arrange
        text = "Les verbes irréguliers en anglais"
        
        # Act
        result_fr = build_quiz_prompt(text, "fr")
        result_en = build_quiz_prompt(text, "en")
        
        # Assert
        assert "Génère uniquement le JSON" in result_fr
        assert "Only return the JSON" in result_en
        assert "variées et pertinentes" in result_fr
        assert "varied and relevant" in result_en

    def test_build_quiz_prompt_format_specification(self):
        """Test que le format JSON est bien spécifié."""
        # Arrange
        text = "Histoire de la Révolution française"
        lang = "fr"
        
        # Act
        result = build_quiz_prompt(text, lang)
        
        # Assert
        assert "exactement ce format" in result
        assert "Choix correct exact" in result
        assert "[" in result and "]" in result  # Array syntax
        assert "{" in result and "}" in result  # Object syntax

    def test_build_quiz_prompt_content_integration(self):
        """Test que le contenu est bien intégré dans le prompt."""
        # Arrange
        text = "Les lois de Newton en physique"
        lang = "fr"
        
        # Act
        result = build_quiz_prompt(text, lang)
        
        # Assert
        assert f"Contenu :\n{text}" in result
        assert text in result
