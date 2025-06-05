from pydantic import BaseModel, ValidationError
from typing import List

class QuizQuestionSchema(BaseModel):
    question: str
    choices: List[str]
    answer: str

class QuizResponseSchema(BaseModel):
    questions: List[QuizQuestionSchema]

def validate_quiz_response(data: dict) -> dict:
    try:
        quiz = QuizResponseSchema(**data)
        return quiz.dict()
    except ValidationError as e:
        raise ValueError(f"Erreur de validation du quiz : {e}")