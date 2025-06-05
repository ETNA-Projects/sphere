from fastapi import UploadFile, HTTPException
from app.infrastructure.file_service import extract_text_from_pdf_bytes
from app.domain.exercise.usecases import generate_exercises_from_text
from app.infrastructure.pdf_generator import generate_exercises_pdf
from io import BytesIO
import logging

logger = logging.getLogger(__name__)

async def generate_exercise_pdf_from_upload(file: UploadFile, lang: str) -> BytesIO:
    try:
        pdf_bytes = await file.read()
        text = extract_text_from_pdf_bytes(pdf_bytes)
        
        if not text.strip():
            raise ValueError("Le fichier est vide ou le texte n'a pas pu être extrait.")

        result = generate_exercises_from_text(text, lang)
        return generate_exercises_pdf(result["exercises"])

    except ValueError as ve:
        logger.warning(f"[ExercisePDF] Erreur de validation: {ve}")
        raise HTTPException(status_code=400, detail=str(ve))

    except Exception as e:
        logger.error(f"[ExercisePDF] Erreur inattendue: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail="Une erreur est survenue lors de la génération du PDF.")
