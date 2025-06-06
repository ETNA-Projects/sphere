from pydantic import BaseModel
from typing import List

class QuizQuestionSchema(BaseModel):
    question: str
    choices: List[str]
    answer: str

class QuizSchema(BaseModel):
    questions: List[QuizQuestionSchema]