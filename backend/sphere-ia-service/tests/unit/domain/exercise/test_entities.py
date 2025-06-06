import pytest
from app.domain.exercise.entities import Exercise, ExerciseList

class TestExercise:
    """Tests pour l'entité Exercise"""

    def test_exercise_creation(self):
        """Test de création d'un exercice"""
        # Arrange & Act
        exercise = Exercise(
            title="Exercice d'analyse",
            instruction="Analysez le document fourni et répondez aux questions"
        )
        
        # Assert
        assert exercise.title == "Exercice d'analyse"
        assert exercise.instruction == "Analysez le document fourni et répondez aux questions"

    def test_exercise_equality(self):
        """Test d'égalité entre exercices"""
        # Arrange
        exercise1 = Exercise(title="Test", instruction="Instruction test")
        exercise2 = Exercise(title="Test", instruction="Instruction test")
        exercise3 = Exercise(title="Autre", instruction="Instruction test")
        
        # Act & Assert
        assert exercise1 == exercise2
        assert exercise1 != exercise3

    def test_exercise_string_representation(self):
        """Test de la représentation string d'un exercice"""
        # Arrange
        exercise = Exercise(title="Test Exercise", instruction="Do this task")
        
        # Act
        result = str(exercise)
        
        # Assert
        assert "Test Exercise" in result
        assert "Do this task" in result

    def test_exercise_with_empty_strings(self):
        """Test avec des chaînes vides"""
        # Arrange & Act
        exercise = Exercise(title="", instruction="")
        
        # Assert
        assert exercise.title == ""
        assert exercise.instruction == ""

    def test_exercise_with_special_characters(self):
        """Test avec des caractères spéciaux"""
        # Arrange & Act
        exercise = Exercise(
            title="Exercice n°1 : L'analyse (complexe)",
            instruction="Analysez les données suivantes :\n- Point 1\n- Point 2"
        )
        
        # Assert
        assert "n°1" in exercise.title
        assert "L'analyse" in exercise.title
        assert "\n- Point 1" in exercise.instruction

class TestExerciseList:
    """Tests pour l'entité ExerciseList"""

    def test_exercise_list_creation_empty(self):
        """Test de création d'une liste vide"""
        # Arrange & Act
        exercise_list = ExerciseList(exercises=[])
        
        # Assert
        assert exercise_list.exercises == []
        assert len(exercise_list.exercises) == 0

    def test_exercise_list_creation_with_exercises(self):
        """Test de création d'une liste avec exercices"""
        # Arrange
        exercise1 = Exercise(title="Ex 1", instruction="Instruction 1")
        exercise2 = Exercise(title="Ex 2", instruction="Instruction 2")
        
        # Act
        exercise_list = ExerciseList(exercises=[exercise1, exercise2])
        
        # Assert
        assert len(exercise_list.exercises) == 2
        assert exercise_list.exercises[0] == exercise1
        assert exercise_list.exercises[1] == exercise2

    def test_exercise_list_add_exercise(self):
        """Test d'ajout d'exercice à la liste"""
        # Arrange
        exercise_list = ExerciseList(exercises=[])
        new_exercise = Exercise(title="Nouvel exercice", instruction="Nouvelle instruction")
        
        # Act
        exercise_list.exercises.append(new_exercise)
        
        # Assert
        assert len(exercise_list.exercises) == 1
        assert exercise_list.exercises[0] == new_exercise

    def test_exercise_list_equality(self):
        """Test d'égalité entre listes d'exercices"""
        # Arrange
        exercise = Exercise(title="Test", instruction="Test instruction")
        list1 = ExerciseList(exercises=[exercise])
        list2 = ExerciseList(exercises=[exercise])
        list3 = ExerciseList(exercises=[])
        
        # Act & Assert
        assert list1 == list2
        assert list1 != list3

    def test_exercise_list_iteration(self):
        """Test d'itération sur la liste d'exercices"""
        # Arrange
        exercises = [
            Exercise(title="Ex 1", instruction="Inst 1"),
            Exercise(title="Ex 2", instruction="Inst 2"),
            Exercise(title="Ex 3", instruction="Inst 3")
        ]
        exercise_list = ExerciseList(exercises=exercises)
        
        # Act
        titles = [ex.title for ex in exercise_list.exercises]
        
        # Assert
        assert titles == ["Ex 1", "Ex 2", "Ex 3"]

    def test_exercise_list_string_representation(self):
        """Test de la représentation string d'une liste d'exercices"""
        # Arrange
        exercise = Exercise(title="Test", instruction="Test instruction")
        exercise_list = ExerciseList(exercises=[exercise])
        
        # Act
        result = str(exercise_list)
        
        # Assert
        assert "Test" in result
        assert "Test instruction" in result

    def test_exercise_list_with_multiple_exercises(self):
        """Test avec plusieurs exercices variés"""
        # Arrange
        exercises = [
            Exercise(title="Exercice théorique", instruction="Expliquez le concept"),
            Exercise(title="Exercice pratique", instruction="Réalisez la tâche suivante"),
            Exercise(title="Exercice d'analyse", instruction="Analysez les résultats"),
            Exercise(title="Exercice de synthèse", instruction="Synthétisez vos conclusions"),
            Exercise(title="Exercice d'évaluation", instruction="Évaluez la pertinence")
        ]
        
        # Act
        exercise_list = ExerciseList(exercises=exercises)
        
        # Assert
        assert len(exercise_list.exercises) == 5
        assert all(isinstance(ex, Exercise) for ex in exercise_list.exercises)
        assert exercise_list.exercises[0].title == "Exercice théorique"
        assert exercise_list.exercises[-1].title == "Exercice d'évaluation"
