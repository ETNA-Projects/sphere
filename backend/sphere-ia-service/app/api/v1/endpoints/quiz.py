# app/api/v1/endpoints/quiz.py
from fastapi import APIRouter, UploadFile, File
from app.controllers.quiz_controller import generate_quiz_endpoint

router = APIRouter(prefix="/quiz", tags=["Quiz"])

@router.post("/")
async def post_quiz(file: UploadFile = File(...), lang: str = "fr"):
    return await generate_quiz_endpoint(file, lang=lang)
