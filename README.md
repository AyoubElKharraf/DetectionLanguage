# Language Detection — MLP Project

A multilayer neural network (MLP) to detect the language of text strings.

## Architecture


## Quick Start

Projet universitaire — détecteur de langue basé sur TF-IDF et un perceptron multi-couches (MLP). Cette application contient un backend Spring Boot (Java/Maven) et une interface frontend légère en React + Vite.

## Contenu du dépôt

- `backend/` : application Spring Boot qui charge le jeu de données, calcule TF-IDF, entraîne un modèle simple et expose une API REST.
- `frontend/` : interface utilisateur React + Vite pour tester la détection de langue.
- `start-app.bat` : script Windows pour lancer les deux parties (si configuré).

## Arborescence importante

- `backend/src/main/resources/dataset.csv` : jeu de données (phrases étiquetées).
- `backend/src/main/java/com/langdetect` : code source backend (contrôleurs, services, modèles).
- `frontend/src` : code source React.

## Prérequis

- Java 11 ou supérieur
- Maven
- Node.js 18+ et `npm` (pour le frontend)
- Git (pour cloner et pousser)

## Exécution — Backend

1. Depuis la racine du projet, aller dans le dossier backend :

```bash
cd backend
```

2. Lancer l'application avec Maven (mode développement) :

```bash
mvn spring-boot:run
```

3. Ou build + exécuter le jar :

```bash
mvn clean package
java -jar target/*.jar
```

L'API sera exposée par défaut sur `http://localhost:8080/api`.

Endpoints importants

- `POST /api/predict` — corps JSON : `{ "text": "votre texte ici" }`. Retourne un objet `PredictionResult` avec les scores/prédiction.
- `GET /api/stats` — retourne des statistiques d'entraînement (format `StatsResult`).

Exemple curl :

```bash
curl -X POST http://localhost:8080/api/predict \
	-H "Content-Type: application/json" \
	-d '{"text":"This is a test sentence."}'
```

## Exécution — Frontend

1. Installer les dépendances :

```bash
cd frontend
npm install
```

2. Lancer le serveur de développement (Vite) :

```bash
npm run dev
```

Ouvrir `http://localhost:5173` (ou l'URL fournie par Vite) pour accéder à l'UI.

Le frontend envoie des requêtes vers `http://localhost:8080/api` par défaut. Si vous lancez backend et frontend sur des hôtes/ports différents, vérifiez `frontend/src/services/api.ts` pour la configuration de base URL.

## Jeu de données

Le fichier `dataset.csv` (dans `backend/src/main/resources`) contient les exemples utilisés pour l'entraînement et l'évaluation. Si vous souhaitez remplacer ou étendre le dataset, conservez le même format CSV attendu par `DatasetLoader`.

## Tests rapides

- Vérifier que le backend répond : `curl http://localhost:8080/api/stats`
- Tester la prédiction via l'UI ou `curl` (exemple plus haut).

## Bonnes pratiques

- Ne commitez pas de fichiers volumineux non nécessaires (modèles entraînés, gros datasets) sans en avoir besoin.
- Ajouter les fichiers d'environnement locaux (ex. `.env`) au `.gitignore` si vous en créez.

## Contribution

1. Forkez le projet
2. Créez une branche descriptive
3. Ouvrez une Pull Request pour revue

## Licence

Ce dépôt est fourni tel quel pour un projet académique. Ajoutez une licence explicite si vous prévoyez une distribution.

---

Si vous voulez, je peux :

- ajouter un `.gitignore` adapté au projet (Java/Maven + Node + IDE)
- enrichir la section API avec des exemples de réponse basés sur le code
- créer des badges CI / build (GitHub Actions)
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
