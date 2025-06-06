from fastapi import UploadFile, HTTPException
from app.infrastructure.file.file_service import extract_text_from_pdf_bytes
from app.domain.exercise.usecases import generate_exercises_from_text
from app.infrastructure.pdf.generator.exercises_generator_pdf import generate_exercises_pdf
from app.mappers.exercise_mapper import entity_to_schema
from fastapi.responses import StreamingResponse
import logging

logger = logging.getLogger(__name__)

async def generate_exercise_pdf_controller(file: UploadFile, lang: str) -> StreamingResponse:
    try:
        pdf_bytes = await file.read()
        text = extract_text_from_pdf_bytes(pdf_bytes)
        
        if not text.strip():
            raise ValueError("Le fichier est vide ou le texte n'a pas pu être extrait.")

        exercises = generate_exercises_from_text(text, lang)
        pdf_buffer = generate_exercises_pdf(exercises)
        return StreamingResponse(
            content=pdf_buffer,
            media_type="application/pdf",
            headers={"Content-Disposition": "attachment; filename=exercises.pdf"},
        )

    except ValueError as ve:
        logger.warning(f"[ExercisePDF] Erreur de validation: {ve}")
        raise HTTPException(status_code=400, detail=str(ve))

    except Exception as e:
        logger.error(f"[ExercisePDF] Erreur inattendue: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail="Une erreur est survenue lors de la génération du PDF.")
