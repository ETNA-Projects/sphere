from fastapi import UploadFile, HTTPException
from app.infrastructure.file.file_service import extract_text_from_file
from app.domain.quiz.usecases import generate_quiz_from_text
from app.mappers.quiz_mapper import entity_to_schema
from app.schemas.quiz import QuizSchema

async def generate_quiz_controller(file: UploadFile, lang: str) -> QuizSchema:
    try:
        text = await extract_text_from_file(file)
        quiz = generate_quiz_from_text(text, lang)
        return entity_to_schema(quiz)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))