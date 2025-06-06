from fastapi import UploadFile, HTTPException
from app.infrastructure.file.file_service import extract_text_from_file
from app.domain.resume.usecases import generate_summary_from_text
from app.mappers.resume_mapper import entity_to_schema
from app.schemas.resume import ResumeSchema

async def generate_resume_controller(file: UploadFile, lang: str) -> ResumeSchema:
    try:
        text = await extract_text_from_file(file)
        summary = generate_summary_from_text(text, lang)
        return entity_to_schema(summary)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
