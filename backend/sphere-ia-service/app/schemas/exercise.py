from pydantic import BaseModel
from typing import List

class ExerciseSchema(BaseModel):
    title: str
    instruction: str

class ExerciseListSchema(BaseModel):
    exercises: List[ExerciseSchema]