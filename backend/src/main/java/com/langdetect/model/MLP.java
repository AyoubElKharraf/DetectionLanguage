package com.langdetect.model;

import java.util.Random;

public class MLP {
    private double[][] w1, w2, w3;
    private double[] b1, b2, b3;
    private final double[] z1, a1, z2, a2, z3;
    private final int inputSize, hidden1, hidden2, outputSize;
    private final Random random = new Random(42);
    
    public MLP(int inputSize, int[] hiddenSizes, int outputSize) {
        this.inputSize = inputSize;
        this.hidden1 = hiddenSizes[0];
        this.hidden2 = hiddenSizes[1];
        this.outputSize = outputSize;
        
        z1 = new double[hidden1];
        a1 = new double[hidden1];
        z2 = new double[hidden2];
        a2 = new double[hidden2];
        z3 = new double[outputSize];
        
        initializeWeights();
    }
    
    private void initializeWeights() {
        w1 = randomMatrix(inputSize, hidden1, Math.sqrt(2.0 / inputSize));
        b1 = new double[hidden1];
        
        w2 = randomMatrix(hidden1, hidden2, Math.sqrt(2.0 / hidden1));
        b2 = new double[hidden2];
        
        w3 = randomMatrix(hidden2, outputSize, Math.sqrt(2.0 / hidden2));
        b3 = new double[outputSize];
    }
    
    private double[][] randomMatrix(int rows, int cols, double scale) {
        double[][] m = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                m[i][j] = (random.nextDouble() - 0.5) * 2 * scale;
            }
        }
        return m;
    }
    
    public double[] forward(double[] input) {
        // Layer 1: input -> hidden1
        for (int j = 0; j < hidden1; j++) {
            z1[j] = b1[j];
            for (int i = 0; i < inputSize; i++) {
                z1[j] += input[i] * w1[i][j];
            }
            a1[j] = Math.max(0, z1[j]); // ReLU
        }
        
        // Layer 2: hidden1 -> hidden2
        for (int j = 0; j < hidden2; j++) {
            z2[j] = b2[j];
            for (int i = 0; i < hidden1; i++) {
                z2[j] += a1[i] * w2[i][j];
            }
            a2[j] = Math.max(0, z2[j]); // ReLU
        }
        
        // Layer 3: hidden2 -> output
        for (int j = 0; j < outputSize; j++) {
            z3[j] = b3[j];
            for (int i = 0; i < hidden2; i++) {
                z3[j] += a2[i] * w3[i][j];
            }
        }
        
        return softmax(z3);
    }
    
    private double[] softmax(double[] z) {
        if (z == null || z.length == 0) {
            return new double[0];
        }

        double maxZ = z[0];
        for (double v : z) {
            if (Double.isFinite(v) && v > maxZ) {
                maxZ = v;
            }
        }

        if (!Double.isFinite(maxZ)) {
            double[] fallback = new double[z.length];
            for (int i = 0; i < fallback.length; i++) {
                fallback[i] = 1.0 / z.length;
            }
            return fallback;
        }

        double[] exp = new double[z.length];
        double sum = 0.0;
        for (int i = 0; i < z.length; i++) {
            if (!Double.isFinite(z[i])) {
                exp[i] = 0.0;
            } else {
                exp[i] = Math.exp(z[i] - maxZ);
            }
            sum += exp[i];
        }

        if (!Double.isFinite(sum) || sum <= 0.0) {
            double[] fallback = new double[z.length];
            for (int i = 0; i < fallback.length; i++) {
                fallback[i] = 1.0 / z.length;
            }
            return fallback;
        }

        for (int i = 0; i < exp.length; i++) {
            exp[i] /= sum;
        }
        return exp;
    }

    private static double clip(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
    
    public void train(double[][] X, int[] y, int epochs, double lr) {
        for (int epoch = 0; epoch < epochs; epoch++) {
            double loss = 0;
            for (int i = 0; i < X.length; i++) {
                double[] pred = forward(X[i]);
                loss -= Math.log(Math.max(1e-10, pred[y[i]]));
                backpropagate(X[i], y[i], lr);
            }
            if (epoch % 10 == 0) {
                System.out.println("Epoch " + epoch + ", Loss: " + (loss / X.length));
            }
        }
    }
    
    private void backpropagate(double[] input, int target, double lr) {
        // Output layer gradient
        double[] dz3 = new double[outputSize];
        double[] pred = forward(input);
        for (int j = 0; j < outputSize; j++) {
            dz3[j] = pred[j] - (j == target ? 1.0 : 0.0);
        }
        
        // Gradient for w3, b3
        for (int j = 0; j < outputSize; j++) {
            double gradB3 = clip(dz3[j], -5.0, 5.0);
            b3[j] -= lr * gradB3;
            for (int i = 0; i < hidden2; i++) {
                double grad = clip(a2[i] * dz3[j], -5.0, 5.0);
                w3[i][j] -= lr * grad;
            }
        }
        
        // Hidden layer 2 gradient
        double[] da2 = new double[hidden2];
        for (int i = 0; i < hidden2; i++) {
            for (int j = 0; j < outputSize; j++) {
                da2[i] += dz3[j] * w3[i][j];
            }
        }
        
        double[] dz2 = new double[hidden2];
        for (int i = 0; i < hidden2; i++) {
            dz2[i] = clip(da2[i] * (z2[i] > 0 ? 1.0 : 0.0), -5.0, 5.0);
        }
        
        // Gradient for w2, b2
        for (int j = 0; j < hidden2; j++) {
            b2[j] -= lr * dz2[j];
            for (int i = 0; i < hidden1; i++) {
                w2[i][j] -= lr * clip(a1[i] * dz2[j], -5.0, 5.0);
            }
        }
        
        // Hidden layer 1 gradient
        double[] da1 = new double[hidden1];
        for (int i = 0; i < hidden1; i++) {
            for (int j = 0; j < hidden2; j++) {
                da1[i] += dz2[j] * w2[i][j];
            }
        }
        
        double[] dz1 = new double[hidden1];
        for (int i = 0; i < hidden1; i++) {
            dz1[i] = clip(da1[i] * (z1[i] > 0 ? 1.0 : 0.0), -5.0, 5.0);
        }
        
        // Gradient for w1, b1
        for (int j = 0; j < hidden1; j++) {
            b1[j] -= lr * dz1[j];
            for (int i = 0; i < inputSize; i++) {
                w1[i][j] -= lr * clip(input[i] * dz1[j], -5.0, 5.0);
            }
        }
    }
    
    public int predict(double[] input) {
        double[] probs = forward(input);
        int maxIdx = 0;
        for (int i = 1; i < probs.length; i++) {
            if (probs[i] > probs[maxIdx]) {
                maxIdx = i;
            }
        }
        return maxIdx;
    }
}

