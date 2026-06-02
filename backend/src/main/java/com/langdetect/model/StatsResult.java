package com.langdetect.model;

import java.util.List;

public class StatsResult {
    public double accuracy;
    public int trainSize;
    public int testSize;
    public List<String> languages;
    
    public StatsResult(double accuracy, int trainSize, int testSize, List<String> languages) {
        this.accuracy = accuracy;
        this.trainSize = trainSize;
        this.testSize = testSize;
        this.languages = languages;
    }
}
