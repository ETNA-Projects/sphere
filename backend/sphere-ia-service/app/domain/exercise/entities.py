from dataclasses import dataclass
from typing import List

@dataclass
class Exercise:
    title: str
    instruction: str

@dataclass
class ExerciseList:
    exercises: List[Exercise]
