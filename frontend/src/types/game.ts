export interface Game {
  id: number;
  imageUrl: string;
  correctAnswer: string;
  playerAnswer?: string;
  revealLevel: number;
  score: number;
  createdAt: string;
  completedAt?: string;
}

export interface AnswerRequest {
  answer: string;
}