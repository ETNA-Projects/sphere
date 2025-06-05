from app.prompts.exercise.generate import build_exercise_prompt
from app.infrastructure.openai_service import ask_openai_json

def generate_exercises_from_text(text: str, lang: str) -> str:
    prompt = build_exercise_prompt(text, lang)
    return ask_openai_json(prompt)
