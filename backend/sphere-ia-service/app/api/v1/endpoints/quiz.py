# app/api/v1/endpoints/quiz.py
from fastapi import APIRouter, UploadFile, File
from app.controllers.quiz_controller import generate_quiz_controller
from app.schemas.quiz import QuizSchema

router = APIRouter(prefix="/quiz", tags=["Quiz"])

@router.post("/")
async def post_quiz(file: UploadFile = File(...), lang: str = "fr") -> QuizSchema:
    return await generate_quiz_controller(file, lang=lang)
