from app.prompts.quiz.generate import build_quiz_prompt
from app.infrastructure.ai.openai_service import ask_openai_json
from app.domain.quiz.entities import Quiz
from app.schemas.quiz import QuizSchema
from pydantic import ValidationError
from app.mappers.quiz_mapper import schema_to_entity

def generate_quiz_from_text(text: str, lang: str) -> Quiz:
    prompt = build_quiz_prompt(text, lang)
    response = ask_openai_json(prompt)

    try:
        schema = QuizSchema.parse_obj(response)
        return schema_to_entity(schema)
    except ValidationError as e:
        raise ValueError(f"Erreur de validation IA : {e}")
