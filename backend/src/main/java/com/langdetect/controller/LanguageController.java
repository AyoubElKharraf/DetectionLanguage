package com.langdetect.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.langdetect.model.PredictionResult;
import com.langdetect.model.StatsResult;
import com.langdetect.service.LanguageService;

@RestController
@RequestMapping("/api")
public class LanguageController {
    
    @Autowired
    private LanguageService languageService;
    
    @PostMapping("/predict")
    public ResponseEntity<?> predict(@RequestBody PredictRequest request) {
        if (request.text == null || request.text.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Error: text cannot be empty");
        }
        
        try {
            PredictionResult result = languageService.predict(request.text);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<StatsResult> getStats() {
        return ResponseEntity.ok(languageService.getStats());
    }
}
