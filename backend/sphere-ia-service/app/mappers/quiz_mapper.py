from app.domain.quiz.entities import Quiz, QuizQuestion
from app.schemas.quiz import QuizSchema

def entity_to_schema(entity: Quiz) -> QuizSchema:
    return QuizSchema(questions=[q.__dict__ for q in entity.questions])

def schema_to_entity(schema: QuizSchema) -> Quiz:
    return Quiz(questions=[QuizQuestion(**q.dict()) for q in schema.questions])
