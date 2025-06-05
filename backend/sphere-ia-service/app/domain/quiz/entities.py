from dataclasses import dataclass
from typing import List

@dataclass
class QuizQuestion:
    question: str
    choices: List[str]
    answer: str

@dataclass
class Quiz:
    questions: List[QuizQuestion]
