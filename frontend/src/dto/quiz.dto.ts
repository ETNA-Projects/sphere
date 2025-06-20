export interface QuizQuestionDto {
  question: string;
  choices: string[];
  answer: string;
}

export interface QuizDto {
  questions: QuizQuestionDto[];
}

export interface CreateQuizRequest {
  questions: QuizQuestionDto[];
}

export interface UpdateQuizRequest {
  questions?: QuizQuestionDto[];
}
