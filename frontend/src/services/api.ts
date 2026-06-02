import axios from 'axios';
import { PredictionResponse, StatsResponse } from '../types/api';

const BASE_URL = 'http://localhost:8080';

const api = axios.create({
  baseURL: BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const predictLanguage = async (text: string): Promise<PredictionResponse> => {
  try {
    const response = await api.post('/api/predict', { text });
    return response.data;
  } catch (error) {
    throw new Error('Failed to predict language');
  }
};

export const getStats = async (): Promise<StatsResponse> => {
  try {
    const response = await api.get('/api/stats');
    return response.data;
  } catch (error) {
    throw new Error('Failed to fetch stats');
  }
};
