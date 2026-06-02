import { useState } from 'react';

interface TextInputProps {
  onDetect: (text: string) => Promise<void>;
  disabled: boolean;
}

const MIN_WORDS = 4;

const countWords = (text: string) =>
  text.trim().split(/\s+/).filter(w => w.length > 0).length;

export const TextInput = ({ onDetect, disabled }: TextInputProps) => {
  const [text, setText] = useState('');

  const wordCount = countWords(text);
  const isTooShort = text.trim().length > 0 && wordCount < MIN_WORDS;

  const handleDetect = async () => {
    if (text.trim()) {
      await onDetect(text);
    }
  };

  const handleClear = () => {
    setText('');
  };

  return (
    <div className="bg-white p-6 rounded-lg shadow-md">
      <label className="block text-sm font-medium text-gray-700 mb-2">
        Enter text to detect language:
      </label>
      <textarea
        value={text}
        onChange={(e) => setText(e.target.value)}
        disabled={disabled}
        rows={4}
        placeholder="Type or paste text here..."
        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent disabled:bg-gray-100"
      />

      {isTooShort && (
        <div className="flex items-start gap-2 mt-3 bg-amber-50 border border-amber-300 text-amber-800 text-sm px-4 py-3 rounded-lg">
          <span className="mt-0.5 text-base">⚠️</span>
          <span>
            Texte trop court pour une detection fiable ({wordCount} mot{wordCount > 1 ? 's' : ''}).
            Entrez au moins <strong>{MIN_WORDS} mots</strong> pour un meilleur résultat.
          </span>
        </div>
      )}

      <div className="flex gap-2 mt-4">
        <button
          onClick={handleDetect}
          disabled={disabled || !text.trim()}
          className="flex-1 bg-blue-500 hover:bg-blue-600 text-white font-medium py-2 px-4 rounded-lg disabled:bg-gray-400 flex items-center justify-center gap-2"
        >
          {disabled && <span className="inline-block animate-spin">⟳</span>}
          Detect Language
        </button>
        <button
          onClick={handleClear}
          disabled={disabled}
          className="bg-gray-300 hover:bg-gray-400 text-gray-800 font-medium py-2 px-4 rounded-lg disabled:bg-gray-200"
        >
          Clear
        </button>
      </div>
    </div>
  );
};
