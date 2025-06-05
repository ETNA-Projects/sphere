from fastapi import UploadFile, HTTPException
from app.infrastructure.file_service import extract_text_from_file
from app.domain.resume.usecases import generate_summary_from_text

async def generate_resume_endpoint(file: UploadFile, lang: str):
    try:
        text = await extract_text_from_file(file)
        summary = generate_summary_from_text(text, lang)
        return {"summary": summary}
    except Exception as e:
        print(e)
        raise HTTPException(status_code=500, detail=str(e))
