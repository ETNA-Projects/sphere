import pytest

from app.prompts.exercise.generate import build_exercise_prompt


class TestExerciseGenerate:
    """Tests simples pour la génération de prompts d'exercices."""

    def test_build_exercise_prompt_french(self):
        """Test de génération de prompt en français."""
        # Arrange
        text = "Les fractions sont des nombres rationnels"
        lang = "fr"
        
        # Act
        result = build_exercise_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert "assistant pédagogique" in result
        assert "5 exercices pédagogiques" in result
        assert text in result
        assert "JSON" in result
        assert "exercises" in result

    def test_build_exercise_prompt_english(self):
        """Test de génération de prompt en anglais."""
        # Arrange
        text = "Mathematics is the study of numbers"
        lang = "en"
        
        # Act
        result = build_exercise_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert "educational assistant" in result
        assert "5 educational exercises" in result
        assert text in result
        assert "JSON" in result
        assert "exercises" in result

    def test_build_exercise_prompt_default_language(self):
        """Test de génération de prompt avec langue par défaut."""
        # Arrange
        text = "Contenu de test"
        
        # Act
        result = build_exercise_prompt(text)
        
        # Assert
        assert isinstance(result, str)
        assert "assistant pédagogique" in result
        assert text in result

    def test_build_exercise_prompt_unsupported_language(self):
        """Test avec une langue non supportée."""
        # Arrange
        text = "Test content"
        lang = "es"
        
        # Act & Assert
        with pytest.raises(ValueError, match="Langue non supportée"):
            build_exercise_prompt(text, lang)

    def test_build_exercise_prompt_empty_text(self):
        """Test avec un texte vide."""
        # Arrange
        text = ""
        lang = "fr"
        
        # Act
        result = build_exercise_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert "assistant pédagogique" in result
        assert len(result) > 0

    def test_build_exercise_prompt_long_text(self):
        """Test avec un texte très long."""
        # Arrange
        text = "Texte très long " * 100
        lang = "fr"
        
        # Act
        result = build_exercise_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert text in result
        assert "assistant pédagogique" in result

    def test_build_exercise_prompt_special_characters(self):
        """Test avec des caractères spéciaux."""
        # Arrange
        text = "Équations avec α, β, γ et symboles : ∞, π, ≠"
        lang = "fr"
        
        # Act
        result = build_exercise_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert text in result
        assert "α" in result
        assert "∞" in result

    def test_build_exercise_prompt_json_structure(self):
        """Test de la présence de la structure JSON attendue."""
        # Arrange
        text = "Géométrie plane"
        lang = "fr"
        
        # Act
        result = build_exercise_prompt(text, lang)
        
        # Assert
        assert '"exercises"' in result
        assert '"title"' in result
        assert '"instruction"' in result
        assert "Titre de l'exercice" in result

    def test_build_exercise_prompt_multiline_text(self):
        """Test avec un texte multi-lignes."""
        # Arrange
        text = """Première ligne
        Deuxième ligne
        Troisième ligne"""
        lang = "en"
        
        # Act
        result = build_exercise_prompt(text, lang)
        
        # Assert
        assert isinstance(result, str)
        assert "Première ligne" in result
        assert "educational assistant" in result

    def test_build_exercise_prompt_number_of_exercises(self):
        """Test que le prompt demande bien 5 exercices."""
        # Arrange
        text = "Algorithmes de tri"
        
        # Act
        result_fr = build_exercise_prompt(text, "fr")
        result_en = build_exercise_prompt(text, "en")
        
        # Assert
        assert "5 exercices" in result_fr
        assert "5 educational exercises" in result_en
