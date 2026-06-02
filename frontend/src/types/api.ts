export interface LanguageScore {
  language: string;
  score: number;
}

export interface PredictionResponse {
  language: string;
  confidence: number;
  topScores: LanguageScore[];
}

export interface StatsResponse {
  accuracy: number;
  trainSize: number;
  testSize: number;
  languages: string[];
}
