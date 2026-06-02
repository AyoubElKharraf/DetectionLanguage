package com.langdetect.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.stereotype.Service;

import com.langdetect.data.DatasetLoader;
import com.langdetect.model.LanguageScore;
import com.langdetect.model.MLP;
import com.langdetect.model.PredictionResult;
import com.langdetect.model.StatsResult;
import com.langdetect.model.TfIdfVectorizer;

@Service
public class LanguageService {
    private MLP mlp;
    private TfIdfVectorizer vectorizer;
    private List<String> languages;
    private Map<String, Integer> languageIndex;
    private double accuracy;
    private int trainSize, testSize;
    
    @PostConstruct
    public void trainOnStartup() throws Exception {
        System.out.println("Loading dataset...");
        List<String[]> data = DatasetLoader.readCsv("dataset.csv");

        // Build language index before shuffle (preserves consistent class indices)
        Set<String> languageSet = new LinkedHashSet<>();
        for (String[] row : data) languageSet.add(row[1]);

        languages = new ArrayList<>(languageSet);
        languageIndex = new HashMap<>();
        for (int i = 0; i < languages.size(); i++) {
            languageIndex.put(languages.get(i), i);
        }

        // Shuffle so every language appears in both train and test sets
        Collections.shuffle(data, new Random(42));

        // Extract texts and labels after shuffle
        List<String> texts = new ArrayList<>();
        int[] labelArray = new int[data.size()];
        for (int i = 0; i < data.size(); i++) {
            texts.add(data.get(i)[0]);
            labelArray[i] = languageIndex.get(data.get(i)[1]);
        }
        
        System.out.println("Vectorizing texts...");
        vectorizer = new TfIdfVectorizer();
        vectorizer.fit(texts);
        
        // Split data: 80% train, 20% test
        int splitIdx = (int) (data.size() * 0.8);
        double[][] X_train = new double[splitIdx][];
        int[] y_train = new int[splitIdx];
        double[][] X_test = new double[data.size() - splitIdx][];
        int[] y_test = new int[data.size() - splitIdx];
        
        for (int i = 0; i < splitIdx; i++) {
            X_train[i] = vectorizer.transform(texts.get(i));
            y_train[i] = labelArray[i];
        }
        
        for (int i = 0; i < X_test.length; i++) {
            X_test[i] = vectorizer.transform(texts.get(splitIdx + i));
            y_test[i] = labelArray[splitIdx + i];
        }
        
        trainSize = splitIdx;
        testSize = X_test.length;
        
        System.out.println("Training MLP model...");
        mlp = new MLP(500, new int[]{128, 64}, languages.size());
        mlp.train(X_train, y_train, 50, 0.001);
        
        System.out.println("Evaluating model...");
        int correct = 0;
        for (int i = 0; i < X_test.length; i++) {
            if (mlp.predict(X_test[i]) == y_test[i]) {
                correct++;
            }
        }
        accuracy = (double) correct / X_test.length;
        System.out.println("Test Accuracy: " + accuracy);
    }
    
    public PredictionResult predict(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Text cannot be empty");
        }
        
        double[] vector = vectorizer.transform(text);
        double[] probs = mlp.forward(vector);
        
        // Find top 3
        List<LanguageScore> topScores = new ArrayList<>();
        for (int i = 0; i < languages.size(); i++) {
            topScores.add(new LanguageScore(languages.get(i), probs[i]));
        }
        topScores.sort((a, b) -> Double.compare(b.score, a.score));
        topScores = topScores.subList(0, Math.min(3, topScores.size()));
        
        String topLanguage = topScores.get(0).language;
        double topConfidence = topScores.get(0).score;
        
        return new PredictionResult(topLanguage, topConfidence, topScores);
    }
    
    public StatsResult getStats() {
        return new StatsResult(accuracy, trainSize, testSize, languages);
    }
}
