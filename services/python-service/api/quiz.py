from fastapi import APIRouter, UploadFile, File
from services.pdf_reader import extract_text_from_pdf
from services.quiz_generator import generate_quiz

router = APIRouter()

@router.post("/")
async def generate_quiz_endpoint(file: UploadFile = File(...)):
    pdf_content = await file.read()
    text = extract_text_from_pdf(pdf_content)
    quiz = generate_quiz(text)
    return {"quiz": quiz}
