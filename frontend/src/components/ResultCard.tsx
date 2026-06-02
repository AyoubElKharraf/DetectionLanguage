import { PredictionResponse } from '../types/api';

const LANGUAGE_FLAGS: Record<string, string> = {
  English: '🇬🇧', French: '🇫🇷', Spanish: '🇪🇸', German: '🇩🇪',
  Italian: '🇮🇹', Portuguese: '🇵🇹', Dutch: '🇳🇱', Russian: '🇷🇺',
  Turkish: '🇹🇷', Swedish: '🇸🇪', Greek: '🇬🇷', Hindi: '🇮🇳',
  Danish: '🇩🇰', Persian: '🇮🇷', Korean: '🇰🇷', Chinese: '🇨🇳',
  Arabic: '🇸🇦',
};

interface ResultCardProps {
  result: PredictionResponse | null;
}

export const ResultCard = ({ result }: ResultCardProps) => {
  if (!result) return null;

  return (
    <div className="bg-gradient-to-r from-blue-50 to-indigo-50 p-6 rounded-lg shadow-md">
      <div className="mb-6">
        <div className="flex items-center gap-3 mb-2">
          <span className="text-4xl">{LANGUAGE_FLAGS[result.language] || '🌐'}</span>
          <div>
            <h2 className="text-2xl font-bold text-gray-800">{result.language}</h2>
            <p className="text-gray-600">
              Confidence: {(result.confidence * 100).toFixed(1)}%
            </p>
          </div>
        </div>
      </div>

      <div className="space-y-3">
        {result.topScores.map((score, idx) => (
          <div key={idx}>
            <div className="flex justify-between mb-1">
              <span className="text-sm font-medium text-gray-700">
                {LANGUAGE_FLAGS[score.language] || '🌐'} {score.language}
              </span>
              <span className="text-sm font-medium text-gray-600">
                {(score.score * 100).toFixed(1)}%
              </span>
            </div>
            <div className="w-full bg-gray-300 rounded-full h-2">
              <div
                className={`h-2 rounded-full ${
                  idx === 0
                    ? 'bg-green-500'
                    : idx === 1
                      ? 'bg-blue-500'
                      : 'bg-yellow-500'
                }`}
                style={{ width: `${score.score * 100}%` }}
              />
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};
