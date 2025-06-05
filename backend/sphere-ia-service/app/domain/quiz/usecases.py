from app.prompts.quiz.generate import build_quiz_prompt
from app.infrastructure.openai_service import ask_openai_json
from app.schemas.quiz import validate_quiz_response
from app.domain.quiz.entities import Quiz, QuizQuestion

def generate_quiz_from_text(text: str, lang: str) -> Quiz:
    prompt = build_quiz_prompt(text, lang)
    response = ask_openai_json(prompt)
    validated_data = validate_quiz_response(response)
    questions = [QuizQuestion(**q) for q in validated_data["questions"]]
    return Quiz(questions=questions)

