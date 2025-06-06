import pytest
from unittest.mock import Mock

from app.mappers.exercise_mapper import entity_to_schema, schema_to_entity
from app.domain.exercise.entities import ExerciseList, Exercise
from app.schemas.exercise import ExerciseListSchema, ExerciseSchema


class TestExerciseMapper:
    """Tests pour le mapper d'exercices."""

    def test_entity_to_schema_simple_exercise(self):
        """Test de conversion d'une entité ExerciseList simple vers un schéma."""
        # Arrange
        exercise = Exercise(
            title="Exercice de mathématiques",
            instruction="Calculez la dérivée de x²"
        )
        entity = ExerciseList(exercises=[exercise])
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert isinstance(result, ExerciseListSchema)
        assert len(result.exercises) == 1
        assert isinstance(result.exercises[0], ExerciseSchema)
        assert result.exercises[0].title == "Exercice de mathématiques"
        assert result.exercises[0].instruction == "Calculez la dérivée de x²"

    def test_entity_to_schema_multiple_exercises(self):
        """Test de conversion d'une entité avec plusieurs exercices vers un schéma."""
        # Arrange
        exercise1 = Exercise(
            title="Exercice 1",
            instruction="Première instruction"
        )
        exercise2 = Exercise(
            title="Exercice 2",
            instruction="Deuxième instruction"
        )
        entity = ExerciseList(exercises=[exercise1, exercise2])
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert isinstance(result, ExerciseListSchema)
        assert len(result.exercises) == 2
        assert result.exercises[0].title == "Exercice 1"
        assert result.exercises[0].instruction == "Première instruction"
        assert result.exercises[1].title == "Exercice 2"
        assert result.exercises[1].instruction == "Deuxième instruction"

    def test_entity_to_schema_empty_list(self):
        """Test de conversion d'une entité avec liste d'exercices vide."""
        # Arrange
        entity = ExerciseList(exercises=[])
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert isinstance(result, ExerciseListSchema)
        assert len(result.exercises) == 0
        assert result.exercises == []

    def test_entity_to_schema_with_special_characters(self):
        """Test de conversion avec des caractères spéciaux."""
        # Arrange
        exercise = Exercise(
            title="Exercice d'évaluation #1 - Français & Maths",
            instruction="Résolvez l'équation: y = 2x + 3 avec x ∈ [0, 10]"
        )
        entity = ExerciseList(exercises=[exercise])
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert result.exercises[0].title == "Exercice d'évaluation #1 - Français & Maths"
        assert result.exercises[0].instruction == "Résolvez l'équation: y = 2x + 3 avec x ∈ [0, 10]"

    def test_schema_to_entity_simple_exercise(self):
        """Test de conversion d'un schéma ExerciseListSchema simple vers une entité."""
        # Arrange
        exercise_schema = ExerciseSchema(
            title="Exercice de physique",
            instruction="Calculez la vitesse"
        )
        schema = ExerciseListSchema(exercises=[exercise_schema])
        
        # Act
        result = schema_to_entity(schema)
        
        # Assert
        assert isinstance(result, ExerciseList)
        assert len(result.exercises) == 1
        assert isinstance(result.exercises[0], Exercise)
        assert result.exercises[0].title == "Exercice de physique"
        assert result.exercises[0].instruction == "Calculez la vitesse"

    def test_schema_to_entity_multiple_exercises(self):
        """Test de conversion d'un schéma avec plusieurs exercices vers une entité."""
        # Arrange
        exercise1_schema = ExerciseSchema(
            title="Premier exercice",
            instruction="Première consigne"
        )
        exercise2_schema = ExerciseSchema(
            title="Deuxième exercice",
            instruction="Deuxième consigne"
        )
        schema = ExerciseListSchema(exercises=[exercise1_schema, exercise2_schema])
        
        # Act
        result = schema_to_entity(schema)
        
        # Assert
        assert isinstance(result, ExerciseList)
        assert len(result.exercises) == 2
        assert result.exercises[0].title == "Premier exercice"
        assert result.exercises[0].instruction == "Première consigne"
        assert result.exercises[1].title == "Deuxième exercice"
        assert result.exercises[1].instruction == "Deuxième consigne"

    def test_schema_to_entity_empty_list(self):
        """Test de conversion d'un schéma avec liste d'exercices vide."""
        # Arrange
        schema = ExerciseListSchema(exercises=[])
        
        # Act
        result = schema_to_entity(schema)
        
        # Assert
        assert isinstance(result, ExerciseList)
        assert len(result.exercises) == 0
        assert result.exercises == []

    def test_schema_to_entity_with_unicode(self):
        """Test de conversion avec des caractères Unicode."""
        # Arrange
        exercise_schema = ExerciseSchema(
            title="Géométrie avancée 📐",
            instruction="Trouvez l'aire du triangle ABC où α = 45°"
        )
        schema = ExerciseListSchema(exercises=[exercise_schema])
        
        # Act
        result = schema_to_entity(schema)
        
        # Assert
        assert result.exercises[0].title == "Géométrie avancée 📐"
        assert result.exercises[0].instruction == "Trouvez l'aire du triangle ABC où α = 45°"

    def test_bidirectional_conversion_consistency(self):
        """Test de cohérence lors de conversion bidirectionnelle."""
        # Arrange
        original_exercise = Exercise(
            title="Test de cohérence",
            instruction="Vérifiez la conversion bidirectionnelle"
        )
        original_entity = ExerciseList(exercises=[original_exercise])
        
        # Act
        schema = entity_to_schema(original_entity)
        converted_back_entity = schema_to_entity(schema)
        
        # Assert
        assert len(converted_back_entity.exercises) == len(original_entity.exercises)
        assert converted_back_entity.exercises[0].title == original_entity.exercises[0].title
        assert converted_back_entity.exercises[0].instruction == original_entity.exercises[0].instruction

    def test_large_exercise_list(self):
        """Test avec une grande liste d'exercices."""
        # Arrange
        exercises = []
        for i in range(100):
            exercises.append(Exercise(
                title=f"Exercice {i + 1}",
                instruction=f"Instruction pour l'exercice numéro {i + 1}"
            ))
        entity = ExerciseList(exercises=exercises)
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert len(schema.exercises) == 100
        assert len(converted_back.exercises) == 100
        assert schema.exercises[50].title == "Exercice 51"
        assert converted_back.exercises[99].instruction == "Instruction pour l'exercice numéro 100"

    def test_exercise_with_long_text(self):
        """Test avec des textes très longs."""
        # Arrange
        long_title = "Titre très long qui dépasse la normale " * 20
        long_instruction = "Instruction très détaillée avec beaucoup de texte " * 50
        
        exercise = Exercise(title=long_title, instruction=long_instruction)
        entity = ExerciseList(exercises=[exercise])
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert schema.exercises[0].title == long_title
        assert schema.exercises[0].instruction == long_instruction
        assert converted_back.exercises[0].title == long_title
        assert converted_back.exercises[0].instruction == long_instruction

    def test_exercise_with_empty_strings(self):
        """Test avec des chaînes vides."""
        # Arrange
        exercise = Exercise(title="", instruction="")
        entity = ExerciseList(exercises=[exercise])
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert schema.exercises[0].title == ""
        assert schema.exercises[0].instruction == ""
        assert converted_back.exercises[0].title == ""
        assert converted_back.exercises[0].instruction == ""
