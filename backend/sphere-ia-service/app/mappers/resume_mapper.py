from app.domain.resume.entities import Resume
from app.schemas.resume import ResumeSchema

def entity_to_schema(entity: Resume) -> ResumeSchema:
    return ResumeSchema(summary=entity.summary)

def schema_to_entity(schema: ResumeSchema) -> Resume:
    return Resume(summary=schema.summary)
