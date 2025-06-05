# app/controllers/quiz_controller.py
from fastapi import UploadFile, HTTPException
from app.infrastructure.file_service import extract_text_from_file
from app.domain.quiz.usecases import generate_quiz_from_text

async def generate_quiz_endpoint(file: UploadFile, lang: str):
    try:
        text = await extract_text_from_file(file)
        quiz = generate_quiz_from_text(text, lang)
        return {"quiz": quiz}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))