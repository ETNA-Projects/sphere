from fastapi import APIRouter, UploadFile, File, HTTPException
from app.controllers.exercise_controller import generate_exercise_pdf_from_upload
from fastapi.responses import StreamingResponse
from app.infrastructure.pdf_generator import generate_exercises_pdf
from app.infrastructure.file_service import extract_text_from_pdf_bytes
from app.domain.exercise.usecases import generate_exercises_from_text

router = APIRouter(prefix="/exercise", tags=["Exercise"])

@router.post("/create-pdf")
async def generate_exercice_pdf(file: UploadFile = File(...), lang: str = "fr"):
    buffer = await generate_exercise_pdf_from_upload(file, lang)
    return StreamingResponse(
        content=buffer,
        media_type="application/pdf",
        headers={"Content-Disposition": "attachment; filename=exercices.pdf"},
    )

