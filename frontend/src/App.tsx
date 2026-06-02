import { useState, useEffect } from 'react';
import { TextInput } from './components/TextInput';
import { ResultCard } from './components/ResultCard';
import { StatsPanel } from './components/StatsPanel';
import { predictLanguage, getStats } from './services/api';
import { PredictionResponse, StatsResponse } from './types/api';
import './App.css';

function App() {
  const [result, setResult] = useState<PredictionResponse | null>(null);
  const [stats, setStats] = useState<StatsResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const loadStats = async () => {
      try {
        const data = await getStats();
        setStats(data);
      } catch (err) {
        setError('Failed to load model stats');
      }
    };
    loadStats();
  }, []);

  const handleDetect = async (text: string) => {
    setLoading(true);
    setError(null);
    try {
      const prediction = await predictLanguage(text);
      setResult(prediction);
    } catch (err) {
      setError('Error detecting language. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-100 to-indigo-100 p-8">
      <div className="max-w-2xl mx-auto">
        <header className="text-center mb-8">
          <h1 className="text-4xl font-bold text-gray-800 mb-2">🌍 Language Detector</h1>
          <p className="text-gray-600">Powered by Neural Network (MLP)</p>
        </header>

        {error && (
          <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
            {error}
          </div>
        )}

        <TextInput onDetect={handleDetect} disabled={loading} />

        <div className="mt-6">
          <ResultCard result={result} />
        </div>

        <div className="mt-6">
          <StatsPanel stats={stats} />
        </div>
      </div>
    </div>
  );
}

export default App;
