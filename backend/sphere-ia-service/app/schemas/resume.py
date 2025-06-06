from pydantic import BaseModel

class ResumeSchema(BaseModel):
    summary: str