# Language Detection — MLP Project

A multilayer neural network (MLP) to detect the language of text strings.

## Architecture

- **Backend**: Java Spring Boot with custom MLP neural network implementation (no ML libraries)
- **Frontend**: React + TypeScript + Tailwind CSS
- **ML Model**: 17-language classifier with TF-IDF vectorization

## Quick Start

### Backend
```bash
cd backend
mvn spring-boot:run
```
Server runs on `http://localhost:8080`

### Frontend
```bash
cd frontend
npm install
npm run dev
```
App runs on `http://localhost:5173`

## API Endpoints

**POST /api/predict**
```json
Request:  { "text": "Bonjour le monde" }
Response: { "language": "French", "confidence": 0.97, "topScores": [...] }
```

**GET /api/stats**
```json
Response: { "accuracy": 0.89, "trainSize": 8270, "testSize": 2067, "languages": [...] }
```

## Supported Languages (17)
Arabic, Chinese, Danish, Dutch, English, French, German, Greek, Hindi, Italian, Korean, Persian, Portuguese, Russian, Spanish, Swedish, Turkish

## Model Details
- **Input**: TF-IDF vectors (500 features)
- **Architecture**: 500 → 128 (ReLU) → 64 (ReLU) → 17 (Softmax)
- **Training**: 50 epochs, SGD with learning rate 0.01
- **Dataset**: ~10,337 samples, 80/20 train/test split
