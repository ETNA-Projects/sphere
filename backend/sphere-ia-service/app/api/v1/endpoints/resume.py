from fastapi import APIRouter, UploadFile, File
from app.controllers.resume_controller import generate_resume_endpoint

router = APIRouter(prefix="/resume", tags=["Résumé"])

@router.post("/")
async def post_resume(file: UploadFile = File(...), lang: str = "fr"):
    return await generate_resume_endpoint(file, lang=lang)
