from app.prompts.exercise.generate import build_exercise_prompt
from app.infrastructure.ai.openai_service import ask_openai_json
from app.domain.exercise.entities import ExerciseList
from app.schemas.exercise import ExerciseListSchema
from pydantic import ValidationError
from app.mappers.exercise_mapper import schema_to_entity

def generate_exercises_from_text(text: str, lang: str) -> ExerciseList:
    prompt = build_exercise_prompt(text, lang)
    response = ask_openai_json(prompt)
    
    try:
        schema = ExerciseListSchema.parse_obj(response)
        return schema_to_entity(schema)
    except ValidationError as e:
        raise ValueError(f"Erreur de validation IA : {e}")
