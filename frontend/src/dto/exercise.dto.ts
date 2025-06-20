export interface ExerciseDto {
  title: string;
  instruction: string;
}

export interface ExerciseListDto {
  exercises: ExerciseDto[];
}

export interface CreateExerciseRequest {
  title: string;
  instruction: string;
}

export interface UpdateExerciseRequest {
  title?: string;
  instruction?: string;
}
