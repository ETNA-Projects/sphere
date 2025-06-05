from fastapi import APIRouter

from app.api.v1.endpoints.quiz import router as quiz_router
from app.api.v1.endpoints.resume import router as resume_router
from app.api.v1.endpoints.exercise import router as exercise_router

router = APIRouter()

router.include_router(quiz_router)
router.include_router(resume_router)
router.include_router(exercise_router)
