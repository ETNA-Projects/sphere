from fastapi import APIRouter, UploadFile, File
from app.controllers.resume_controller import generate_resume_controller
from app.schemas.resume import ResumeSchema

router = APIRouter(prefix="/resume", tags=["Résumé"])

@router.post("/")
async def post_resume(file: UploadFile = File(...), lang: str = "fr") -> ResumeSchema:
    return await generate_resume_controller(file, lang=lang)
