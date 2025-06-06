from app.prompts.resume.generate import build_summary_prompt
from app.infrastructure.ai.openai_service import ask_openai_json
from app.domain.resume.entities import Resume
from app.schemas.resume import ResumeSchema
from pydantic import ValidationError
from app.mappers.resume_mapper import schema_to_entity

def generate_summary_from_text(text: str, lang: str) -> Resume:
    prompt = build_summary_prompt(text, lang)
    response = ask_openai_json(prompt)
    
    try:
        schema = ResumeSchema.parse_obj(response)
        return schema_to_entity(schema)
    except ValidationError as e:
        raise ValueError(f"Erreur de validation IA : {e}")
