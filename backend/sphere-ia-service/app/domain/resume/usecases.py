from app.prompts.resume.generate import build_summary_prompt
from app.infrastructure.openai_service import ask_openai_raw

def generate_summary_from_text(text: str, lang: str) -> str:
    prompt = build_summary_prompt(text, lang)
    return ask_openai_raw(prompt)
