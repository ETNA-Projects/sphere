from fastapi import APIRouter, UploadFile, File
from services.pdf_reader import extract_text_from_pdf
from services.summarizer import summarize_text

router = APIRouter()

@router.post("/")
async def generate_summary(file: UploadFile = File(...)):
    pdf_content = await file.read()
    text = extract_text_from_pdf(pdf_content)
    title, summary = summarize_text(text)
    return {"title": title, "summary": summary}
