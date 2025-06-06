from fastapi import APIRouter, UploadFile, File
from app.controllers.exercise_controller import generate_exercise_pdf_controller
from fastapi.responses import StreamingResponse

router = APIRouter(prefix="/exercise", tags=["Exercise"])

@router.post("/create-pdf")
async def generate_exercise_pdf(file: UploadFile = File(...), lang: str = "fr") -> StreamingResponse:
    return await generate_exercise_pdf_controller(file, lang); 

