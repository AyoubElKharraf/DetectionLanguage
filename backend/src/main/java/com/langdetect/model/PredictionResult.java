package com.langdetect.model;

import java.util.List;

public class PredictionResult {
    public String language;
    public double confidence;
    public List<LanguageScore> topScores;
    
    public PredictionResult(String language, double confidence, List<LanguageScore> topScores) {
        this.language = language;
        this.confidence = confidence;
        this.topScores = topScores;
    }
}
