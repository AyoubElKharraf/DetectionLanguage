package com.langdetect.controller;

public class PredictRequest {
    public String text;
    
    public PredictRequest() {}
    
    public PredictRequest(String text) {
        this.text = text;
    }
}
