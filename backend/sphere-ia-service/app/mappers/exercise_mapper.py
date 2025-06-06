from app.domain.exercise.entities import ExerciseList, Exercise
from app.schemas.exercise import ExerciseListSchema, ExerciseSchema

def entity_to_schema(entity: ExerciseList) -> ExerciseListSchema:
    return ExerciseListSchema(exercises=[ExerciseSchema(**e.__dict__) for e in entity.exercises])

def schema_to_entity(schema: ExerciseListSchema) -> ExerciseList:
    return ExerciseList(exercises=[Exercise(**e.dict()) for e in schema.exercises])
