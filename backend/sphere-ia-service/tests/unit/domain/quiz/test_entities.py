import pytest
from app.domain.quiz.entities import Quiz, QuizQuestion

class TestQuizQuestion:
    """Tests pour l'entité QuizQuestion"""

    def test_quiz_question_creation(self):
        """Test de création d'une question de quiz"""
        # Arrange & Act
        question = QuizQuestion(
            question="Quelle est la capitale de la France ?",
            choices=["Paris", "Lyon", "Marseille", "Toulouse"],
            answer="Paris"
        )
        
        # Assert
        assert question.question == "Quelle est la capitale de la France ?"
        assert question.choices == ["Paris", "Lyon", "Marseille", "Toulouse"]
        assert question.answer == "Paris"

    def test_quiz_question_equality(self):
        """Test d'égalité entre questions de quiz"""
        # Arrange
        question1 = QuizQuestion(
            question="Test question",
            choices=["A", "B", "C"],
            answer="A"
        )
        question2 = QuizQuestion(
            question="Test question",
            choices=["A", "B", "C"],
            answer="A"
        )
        question3 = QuizQuestion(
            question="Other question",
            choices=["A", "B", "C"],
            answer="A"
        )
        
        # Act & Assert
        assert question1 == question2
        assert question1 != question3

    def test_quiz_question_string_representation(self):
        """Test de la représentation string d'une question"""
        # Arrange
        question = QuizQuestion(
            question="What is Python?",
            choices=["Language", "Snake", "Tool"],
            answer="Language"
        )
        
        # Act
        result = str(question)
        
        # Assert
        assert "What is Python?" in result
        assert "Language" in result

    def test_quiz_question_with_empty_choices(self):
        """Test avec une liste de choix vide"""
        # Arrange & Act
        question = QuizQuestion(
            question="Empty choices question",
            choices=[],
            answer=""
        )
        
        # Assert
        assert question.choices == []
        assert question.answer == ""

    def test_quiz_question_with_many_choices(self):
        """Test avec plusieurs choix"""
        # Arrange
        choices = ["Choice A", "Choice B", "Choice C", "Choice D", "Choice E"]
        
        # Act
        question = QuizQuestion(
            question="Multiple choice question",
            choices=choices,
            answer="Choice C"
        )
        
        # Assert
        assert len(question.choices) == 5
        assert question.answer in question.choices

class TestQuiz:
    """Tests pour l'entité Quiz"""

    def test_quiz_creation_empty(self):
        """Test de création d'un quiz vide"""
        # Arrange & Act
        quiz = Quiz(questions=[])
        
        # Assert
        assert quiz.questions == []
        assert len(quiz.questions) == 0

    def test_quiz_creation_with_questions(self):
        """Test de création d'un quiz avec questions"""
        # Arrange
        question1 = QuizQuestion(
            question="Question 1",
            choices=["A", "B"],
            answer="A"
        )
        question2 = QuizQuestion(
            question="Question 2",
            choices=["C", "D"],
            answer="D"
        )
        
        # Act
        quiz = Quiz(questions=[question1, question2])
        
        # Assert
        assert len(quiz.questions) == 2
        assert quiz.questions[0] == question1
        assert quiz.questions[1] == question2

    def test_quiz_add_question(self):
        """Test d'ajout de question au quiz"""
        # Arrange
        quiz = Quiz(questions=[])
        new_question = QuizQuestion(
            question="New question",
            choices=["Yes", "No"],
            answer="Yes"
        )
        
        # Act
        quiz.questions.append(new_question)
        
        # Assert
        assert len(quiz.questions) == 1
        assert quiz.questions[0] == new_question

    def test_quiz_equality(self):
        """Test d'égalité entre quiz"""
        # Arrange
        question = QuizQuestion(
            question="Test",
            choices=["A", "B"],
            answer="A"
        )
        quiz1 = Quiz(questions=[question])
        quiz2 = Quiz(questions=[question])
        quiz3 = Quiz(questions=[])
        
        # Act & Assert
        assert quiz1 == quiz2
        assert quiz1 != quiz3

    def test_quiz_iteration(self):
        """Test d'itération sur les questions du quiz"""
        # Arrange
        questions = [
            QuizQuestion(question="Q1", choices=["A"], answer="A"),
            QuizQuestion(question="Q2", choices=["B"], answer="B"),
            QuizQuestion(question="Q3", choices=["C"], answer="C")
        ]
        quiz = Quiz(questions=questions)
        
        # Act
        question_texts = [q.question for q in quiz.questions]
        
        # Assert
        assert question_texts == ["Q1", "Q2", "Q3"]

    def test_quiz_string_representation(self):
        """Test de la représentation string d'un quiz"""
        # Arrange
        question = QuizQuestion(
            question="Test question",
            choices=["Option A"],
            answer="Option A"
        )
        quiz = Quiz(questions=[question])
        
        # Act
        result = str(quiz)
        
        # Assert
        assert "Test question" in result

    def test_quiz_with_multiple_choice_questions(self):
        """Test avec plusieurs questions à choix multiples"""
        # Arrange
        questions = [
            QuizQuestion(
                question="Quel est le langage de programmation le plus utilisé en 2024?",
                choices=["Python", "JavaScript", "Java", "C++"],
                answer="JavaScript"
            ),
            QuizQuestion(
                question="Qu'est-ce que l'IA?",
                choices=["Intelligence Artificielle", "Interface Automatique", "Inconnu"],
                answer="Intelligence Artificielle"
            ),
            QuizQuestion(
                question="Quelle est la capitale du Japon?",
                choices=["Tokyo", "Osaka", "Kyoto", "Hiroshima"],
                answer="Tokyo"
            )
        ]
        
        # Act
        quiz = Quiz(questions=questions)
        
        # Assert
        assert len(quiz.questions) == 3
        assert all(isinstance(q, QuizQuestion) for q in quiz.questions)
        assert quiz.questions[0].answer == "JavaScript"
        assert quiz.questions[2].answer == "Tokyo"
