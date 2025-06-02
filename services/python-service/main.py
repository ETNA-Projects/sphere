from fastapi import FastAPI
from api import resume, quiz

app = FastAPI()

app.include_router(resume.router, prefix="/resume", tags=["Résumé"])
app.include_router(quiz.router, prefix="/quiz", tags=["Quiz"])
