import { StatsResponse } from '../types/api';

interface StatsPanelProps {
  stats: StatsResponse | null;
}

export const StatsPanel = ({ stats }: StatsPanelProps) => {
  if (!stats) return null;

  return (
    <div className="bg-white p-6 rounded-lg shadow-md">
      <h3 className="text-xl font-bold text-gray-800 mb-4">Model Statistics</h3>
      
      <div className="grid grid-cols-3 gap-4 mb-6">
        <div className="bg-blue-50 p-4 rounded-lg">
          <p className="text-sm text-gray-600">Accuracy</p>
          <p className="text-2xl font-bold text-blue-600">
            {(stats.accuracy * 100).toFixed(1)}%
          </p>
        </div>
        <div className="bg-green-50 p-4 rounded-lg">
          <p className="text-sm text-gray-600">Train Size</p>
          <p className="text-2xl font-bold text-green-600">{stats.trainSize}</p>
        </div>
        <div className="bg-purple-50 p-4 rounded-lg">
          <p className="text-sm text-gray-600">Test Size</p>
          <p className="text-2xl font-bold text-purple-600">{stats.testSize}</p>
        </div>
      </div>

      <div>
        <p className="text-sm font-medium text-gray-700 mb-3">
          Supported Languages ({stats.languages.length})
        </p>
        <div className="flex flex-wrap gap-2">
          {stats.languages.map((lang) => (
            <span key={lang} className="bg-gray-200 text-gray-800 px-3 py-1 rounded-full text-sm">
              {lang}
            </span>
          ))}
        </div>
      </div>
    </div>
  );
};
