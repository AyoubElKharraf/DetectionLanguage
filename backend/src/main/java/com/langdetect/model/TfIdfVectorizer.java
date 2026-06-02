package com.langdetect.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class TfIdfVectorizer {
    private static final int VOCAB_SIZE = 500;
    // \p{L} = toute lettre Unicode (arabe, chinois, grec, cyrillique, latin, etc.)
    // \p{N} = tout chiffre Unicode
    private static final Pattern TOKEN_PATTERN = Pattern.compile("[^\\p{L}\\p{N}]+");
    
    private Map<String, Integer> vocabulary;
    private Map<String, Double> idf;
    
    public void fit(List<String> texts) {
        Map<String, Integer> termFreq = new HashMap<>();
        Map<String, Integer> docFreq = new HashMap<>();
        
        for (String text : texts) {
            Set<String> uniqueTerms = new HashSet<>();
            String[] tokens = tokenize(text);
            
            for (String token : tokens) {
                termFreq.put(token, termFreq.getOrDefault(token, 0) + 1);
                uniqueTerms.add(token);
            }
            
            for (String term : uniqueTerms) {
                docFreq.put(term, docFreq.getOrDefault(term, 0) + 1);
            }
        }
        
        // Calculate TF-IDF and select top 500
        double N = texts.size();
        Map<String, Double> tfidf = new HashMap<>();
        
        for (String term : termFreq.keySet()) {
            double tf = termFreq.get(term) / (double) texts.size();
            double idf_val = Math.log(N / docFreq.get(term));
            tfidf.put(term, tf * idf_val);
        }
        
        // Sort and keep top 500
        List<String> topTerms = tfidf.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(VOCAB_SIZE)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // Build vocabulary with indices
        vocabulary = new LinkedHashMap<>();
        int idx = 0;
        for (String term : topTerms) {
            vocabulary.put(term, idx++);
        }
        
        // Calculate IDF values for transform
        idf = new HashMap<>();
        for (String term : vocabulary.keySet()) {
            double idf_val = Math.log(N / docFreq.getOrDefault(term, 1));
            idf.put(term, idf_val);
        }
    }
    
    public double[] transform(String text) {
        double[] vector = new double[VOCAB_SIZE];
        String[] tokens = tokenize(text);
        
        Map<String, Integer> tf = new HashMap<>();
        for (String token : tokens) {
            tf.put(token, tf.getOrDefault(token, 0) + 1);
        }
        
        for (String term : tf.keySet()) {
            if (vocabulary.containsKey(term)) {
                int idx = vocabulary.get(term);
                double tfidf = tf.get(term) * idf.getOrDefault(term, 0.0);
                vector[idx] = tfidf;
            }
        }
        
        // L2 normalization to prevent numerical instability
        double norm = 0;
        for (double v : vector) {
            norm += v * v;
        }
        if (norm > 0) {
            norm = Math.sqrt(norm);
            for (int i = 0; i < vector.length; i++) {
                vector[i] /= norm;
            }
        }
        
        return vector;
    }
    
    private String[] tokenize(String text) {
        String lower = text.toLowerCase();
        String[] raw = TOKEN_PATTERN.split(lower);
        List<String> tokens = new ArrayList<>();
        for (String t : raw) {
            if (!t.isEmpty()) tokens.add(t);
        }
        return tokens.toArray(new String[0]);
    }
    
    public int getVocabSize() {
        return VOCAB_SIZE;
    }
}
