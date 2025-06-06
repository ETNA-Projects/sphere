import pytest
from unittest.mock import Mock

from app.mappers.quiz_mapper import entity_to_schema, schema_to_entity
from app.domain.quiz.entities import Quiz, QuizQuestion
from app.schemas.quiz import QuizSchema, QuizQuestionSchema


class TestQuizMapper:
    """Tests pour le mapper de quiz."""

    def test_entity_to_schema_simple_quiz(self):
        """Test de conversion d'une entité Quiz simple vers un schéma."""
        # Arrange
        question = QuizQuestion(
            question="Quelle est la capitale de la France ?",
            choices=["Paris", "Lyon", "Marseille", "Toulouse"],
            answer="Paris"
        )
        entity = Quiz(questions=[question])
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert isinstance(result, QuizSchema)
        assert len(result.questions) == 1
        assert isinstance(result.questions[0], QuizQuestionSchema)
        assert result.questions[0].question == "Quelle est la capitale de la France ?"
        assert result.questions[0].choices == ["Paris", "Lyon", "Marseille", "Toulouse"]
        assert result.questions[0].answer == "Paris"

    def test_entity_to_schema_multiple_questions(self):
        """Test de conversion d'une entité avec plusieurs questions vers un schéma."""
        # Arrange
        question1 = QuizQuestion(
            question="Combien font 2 + 2 ?",
            choices=["3", "4", "5", "6"],
            answer="4"
        )
        question2 = QuizQuestion(
            question="Quelle est la couleur du ciel ?",
            choices=["Rouge", "Bleu", "Vert", "Jaune"],
            answer="Bleu"
        )
        entity = Quiz(questions=[question1, question2])
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert isinstance(result, QuizSchema)
        assert len(result.questions) == 2
        assert result.questions[0].question == "Combien font 2 + 2 ?"
        assert result.questions[0].answer == "4"
        assert result.questions[1].question == "Quelle est la couleur du ciel ?"
        assert result.questions[1].answer == "Bleu"

    def test_entity_to_schema_empty_quiz(self):
        """Test de conversion d'une entité avec liste de questions vide."""
        # Arrange
        entity = Quiz(questions=[])
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert isinstance(result, QuizSchema)
        assert len(result.questions) == 0
        assert result.questions == []

    def test_entity_to_schema_with_special_characters(self):
        """Test de conversion avec des caractères spéciaux."""
        # Arrange
        question = QuizQuestion(
            question="Quel est le résultat de l'équation x² + 2x - 3 = 0 ?",
            choices=["x = 1 ou x = -3", "x = 2 ou x = -1", "x = 0", "∅"],
            answer="x = 1 ou x = -3"
        )
        entity = Quiz(questions=[question])
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert result.questions[0].question == "Quel est le résultat de l'équation x² + 2x - 3 = 0 ?"
        assert "x = 1 ou x = -3" in result.questions[0].choices
        assert result.questions[0].answer == "x = 1 ou x = -3"

    def test_entity_to_schema_binary_choices(self):
        """Test avec des choix binaires (vrai/faux)."""
        # Arrange
        question = QuizQuestion(
            question="La Terre est-elle ronde ?",
            choices=["Vrai", "Faux"],
            answer="Vrai"
        )
        entity = Quiz(questions=[question])
        
        # Act
        result = entity_to_schema(entity)
        
        # Assert
        assert len(result.questions[0].choices) == 2
        assert result.questions[0].choices == ["Vrai", "Faux"]
        assert result.questions[0].answer == "Vrai"

    def test_schema_to_entity_simple_quiz(self):
        """Test de conversion d'un schéma QuizSchema simple vers une entité."""
        # Arrange
        question_schema = QuizQuestionSchema(
            question="Quelle est la langue officielle du Brésil ?",
            choices=["Espagnol", "Portugais", "Français", "Anglais"],
            answer="Portugais"
        )
        schema = QuizSchema(questions=[question_schema])
        
        # Act
        result = schema_to_entity(schema)
        
        # Assert
        assert isinstance(result, Quiz)
        assert len(result.questions) == 1
        assert isinstance(result.questions[0], QuizQuestion)
        assert result.questions[0].question == "Quelle est la langue officielle du Brésil ?"
        assert result.questions[0].choices == ["Espagnol", "Portugais", "Français", "Anglais"]
        assert result.questions[0].answer == "Portugais"

    def test_schema_to_entity_multiple_questions(self):
        """Test de conversion d'un schéma avec plusieurs questions vers une entité."""
        # Arrange
        question1_schema = QuizQuestionSchema(
            question="Première question",
            choices=["A", "B", "C", "D"],
            answer="A"
        )
        question2_schema = QuizQuestionSchema(
            question="Deuxième question",
            choices=["1", "2", "3", "4"],
            answer="2"
        )
        schema = QuizSchema(questions=[question1_schema, question2_schema])
        
        # Act
        result = schema_to_entity(schema)
        
        # Assert
        assert isinstance(result, Quiz)
        assert len(result.questions) == 2
        assert result.questions[0].question == "Première question"
        assert result.questions[0].answer == "A"
        assert result.questions[1].question == "Deuxième question"
        assert result.questions[1].answer == "2"

    def test_schema_to_entity_empty_quiz(self):
        """Test de conversion d'un schéma avec liste de questions vide."""
        # Arrange
        schema = QuizSchema(questions=[])
        
        # Act
        result = schema_to_entity(schema)
        
        # Assert
        assert isinstance(result, Quiz)
        assert len(result.questions) == 0
        assert result.questions == []

    def test_schema_to_entity_with_unicode(self):
        """Test de conversion avec des caractères Unicode."""
        # Arrange
        question_schema = QuizQuestionSchema(
            question="Quel symbole représente l'infini ? ∞",
            choices=["α", "β", "∞", "π"],
            answer="∞"
        )
        schema = QuizSchema(questions=[question_schema])
        
        # Act
        result = schema_to_entity(schema)
        
        # Assert
        assert result.questions[0].question == "Quel symbole représente l'infini ? ∞"
        assert result.questions[0].answer == "∞"
        assert "∞" in result.questions[0].choices

    def test_bidirectional_conversion_consistency(self):
        """Test de cohérence lors de conversion bidirectionnelle."""
        # Arrange
        original_question = QuizQuestion(
            question="Test de cohérence",
            choices=["Option 1", "Option 2", "Option 3"],
            answer="Option 2"
        )
        original_entity = Quiz(questions=[original_question])
        
        # Act
        schema = entity_to_schema(original_entity)
        converted_back_entity = schema_to_entity(schema)
        
        # Assert
        assert len(converted_back_entity.questions) == len(original_entity.questions)
        assert converted_back_entity.questions[0].question == original_entity.questions[0].question
        assert converted_back_entity.questions[0].choices == original_entity.questions[0].choices
        assert converted_back_entity.questions[0].answer == original_entity.questions[0].answer

    def test_large_quiz(self):
        """Test avec un grand nombre de questions."""
        # Arrange
        questions = []
        for i in range(50):
            questions.append(QuizQuestion(
                question=f"Question {i + 1}",
                choices=[f"Choix A{i}", f"Choix B{i}", f"Choix C{i}", f"Choix D{i}"],
                answer=f"Choix A{i}"
            ))
        entity = Quiz(questions=questions)
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert len(schema.questions) == 50
        assert len(converted_back.questions) == 50
        assert schema.questions[25].question == "Question 26"
        assert converted_back.questions[49].answer == "Choix A49"

    def test_question_with_many_choices(self):
        """Test avec une question ayant beaucoup de choix."""
        # Arrange
        many_choices = [f"Option {i + 1}" for i in range(10)]
        question = QuizQuestion(
            question="Question avec beaucoup de choix",
            choices=many_choices,
            answer="Option 5"
        )
        entity = Quiz(questions=[question])
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert len(schema.questions[0].choices) == 10
        assert len(converted_back.questions[0].choices) == 10
        assert schema.questions[0].answer == "Option 5"
        assert converted_back.questions[0].answer == "Option 5"

    def test_question_with_long_text(self):
        """Test avec des textes très longs."""
        # Arrange
        long_question = "Question très longue avec beaucoup de détails " * 20
        long_choices = [f"Choix détaillé numéro {i + 1} avec description complète" * 5 
                       for i in range(4)]
        long_answer = long_choices[1]
        
        question = QuizQuestion(
            question=long_question,
            choices=long_choices,
            answer=long_answer
        )
        entity = Quiz(questions=[question])
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert schema.questions[0].question == long_question
        assert schema.questions[0].answer == long_answer
        assert converted_back.questions[0].question == long_question
        assert converted_back.questions[0].answer == long_answer

    def test_question_with_empty_strings(self):
        """Test avec des chaînes vides."""
        # Arrange
        question = QuizQuestion(
            question="",
            choices=["", "Choix valide", ""],
            answer=""
        )
        entity = Quiz(questions=[question])
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert schema.questions[0].question == ""
        assert schema.questions[0].answer == ""
        assert converted_back.questions[0].question == ""
        assert converted_back.questions[0].answer == ""
        assert "" in converted_back.questions[0].choices

    def test_mixed_language_quiz(self):
        """Test avec un quiz multilingue."""
        # Arrange
        question_fr = QuizQuestion(
            question="Comment dit-on 'bonjour' en anglais ?",
            choices=["Hello", "Goodbye", "Thank you", "Please"],
            answer="Hello"
        )
        question_en = QuizQuestion(
            question="What is 'au revoir' in English?",
            choices=["Hello", "Goodbye", "Thank you", "Please"],
            answer="Goodbye"
        )
        entity = Quiz(questions=[question_fr, question_en])
        
        # Act
        schema = entity_to_schema(entity)
        converted_back = schema_to_entity(schema)
        
        # Assert
        assert len(converted_back.questions) == 2
        assert converted_back.questions[0].question == "Comment dit-on 'bonjour' en anglais ?"
        assert converted_back.questions[1].question == "What is 'au revoir' in English?"
        assert converted_back.questions[0].answer == "Hello"
        assert converted_back.questions[1].answer == "Goodbye"
