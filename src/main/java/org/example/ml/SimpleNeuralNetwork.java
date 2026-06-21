package org.example.ml;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Random;

public class SimpleNeuralNetwork {
    private final int inputSize;
    private final int hiddenSize;
    private final int outputSize;

    private final double[][] inputToHiddenWeights;
    private final double[] hiddenBiases;

    private final double[][] hiddenToOutputWeights;
    private final double[] outputBiases;

    private final Random random = new Random(42);

    public SimpleNeuralNetwork(int inputSize, int hiddenSize, int outputSize) {
        this.inputSize = inputSize;
        this.hiddenSize = hiddenSize;
        this.outputSize = outputSize;

        this.inputToHiddenWeights = new double[hiddenSize][inputSize];
        this.hiddenBiases = new double[hiddenSize];

        this.hiddenToOutputWeights = new double[outputSize][hiddenSize];
        this.outputBiases = new double[outputSize];

        initializeWeights();
    }

    private void initializeWeights() {
        for (int hidden = 0; hidden < hiddenSize; hidden++) {
            for (int input = 0; input < inputSize; input++) {
                inputToHiddenWeights[hidden][input] = random.nextGaussian() * 0.01;
            }
            hiddenBiases[hidden] = 0.0;
        }

        for (int output = 0; output < outputSize; output++) {
            for (int hidden = 0; hidden < hiddenSize; hidden++) {
                hiddenToOutputWeights[output][hidden] = random.nextGaussian() * 0.01;
            }
            outputBiases[output] = 0.0;
        }
    }

    public void train(double[] input, int correctLabel, double learningRate) {
        ForwardPass forward = forward(input);

        double[] outputErrors = new double[outputSize];

        for (int output = 0; output < outputSize; output++) {
            double target = output == correctLabel ? 1.0 : 0.0;
            outputErrors[output] = forward.outputProbabilities[output] - target;
        }

        double[] hiddenErrors = new double[hiddenSize];

        for (int hidden = 0; hidden < hiddenSize; hidden++) {
            double error = 0.0;

            for (int output = 0; output < outputSize; output++) {
                error += outputErrors[output] * hiddenToOutputWeights[output][hidden];
            }

            hiddenErrors[hidden] = error * reluDerivative(forward.hiddenValues[hidden]);
        }

        for (int output = 0; output < outputSize; output++) {
            for (int hidden = 0; hidden < hiddenSize; hidden++) {
                hiddenToOutputWeights[output][hidden] -= learningRate * outputErrors[output] * forward.hiddenValues[hidden];
            }

            outputBiases[output] -= learningRate * outputErrors[output];
        }

        for (int hidden = 0; hidden < hiddenSize; hidden++) {
            for (int i = 0; i < inputSize; i++) {
                inputToHiddenWeights[hidden][i] -= learningRate * hiddenErrors[hidden] * input[i];
            }

            hiddenBiases[hidden] -= learningRate * hiddenErrors[hidden];
        }
    }

    public double[] predict(double[] input) {
        return forward(input).outputProbabilities;
    }

    public int predictClass(double[] input) {
        double[] probabilities = predict(input);

        int bestIndex = 0;
        double bestValue = probabilities[0];

        for (int i = 1; i < probabilities.length; i++) {
            if (probabilities[i] > bestValue) {
                bestValue = probabilities[i];
                bestIndex = i;
            }
        }

        return bestIndex;
    }

    public void save(File file) throws IOException {
        File parent = file.getParentFile();

        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(file))) {
            out.writeUTF("JAVA_OCR_MODEL");
            out.writeInt(1);

            out.writeInt(inputSize);
            out.writeInt(hiddenSize);
            out.writeInt(outputSize);

            for (int hidden = 0; hidden < hiddenSize; hidden++) {
                for (int input = 0; input < inputSize; input++) {
                    out.writeDouble(inputToHiddenWeights[hidden][input]);
                }
            }

            for (double hiddenBias : hiddenBiases) {
                out.writeDouble(hiddenBias);
            }

            for (int output = 0; output < outputSize; output++) {
                for (int hidden = 0; hidden < hiddenSize; hidden++) {
                    out.writeDouble(hiddenToOutputWeights[output][hidden]);
                }
            }

            for (double outputBias : outputBiases) {
                out.writeDouble(outputBias);
            }
        }
    }

    public static SimpleNeuralNetwork load(File file) throws IOException {
        try (DataInputStream in = new DataInputStream(new FileInputStream(file))) {
            String magic = in.readUTF();

            if (!"JAVA_OCR_MODEL".equals(magic)) {
                throw new IOException("Invalid model file: " + file.getAbsolutePath());
            }

            int version = in.readInt();

            if (version != 1) {
                throw new IOException("Unsupported model version: " + version);
            }

            int inputSize = in.readInt();
            int hiddenSize = in.readInt();
            int outputSize = in.readInt();

            SimpleNeuralNetwork network = new SimpleNeuralNetwork(inputSize, hiddenSize, outputSize);

            for (int hidden = 0; hidden < hiddenSize; hidden++) {
                for (int input = 0; input < inputSize; input++) {
                    network.inputToHiddenWeights[hidden][input] = in.readDouble();
                }
            }

            for (int hidden = 0; hidden < hiddenSize; hidden++) {
                network.hiddenBiases[hidden] = in.readDouble();
            }

            for (int output = 0; output < outputSize; output++) {
                for (int hidden = 0; hidden < hiddenSize; hidden++) {
                    network.hiddenToOutputWeights[output][hidden] = in.readDouble();
                }
            }

            for (int output = 0; output < outputSize; output++) {
                network.outputBiases[output] = in.readDouble();
            }

            return network;
        }
    }

    private ForwardPass forward(double[] input) {
        if (input.length != inputSize) {
            throw new IllegalArgumentException("Expected input size " + inputSize + " but got " + input.length);
        }

        double[] hiddenValues = new double[hiddenSize];

        for (int hidden = 0; hidden < hiddenSize; hidden++) {
            double sum = hiddenBiases[hidden];

            for (int i = 0; i < inputSize; i++) {
                sum += inputToHiddenWeights[hidden][i] * input[i];
            }

            hiddenValues[hidden] = relu(sum);
        }

        double[] outputLogits = new double[outputSize];

        for (int output = 0; output < outputSize; output++) {
            double sum = outputBiases[output];

            for (int hidden = 0; hidden < hiddenSize; hidden++) {
                sum += hiddenToOutputWeights[output][hidden] * hiddenValues[hidden];
            }

            outputLogits[output] = sum;
        }

        double[] outputProbabilities = softmax(outputLogits);

        return new ForwardPass(hiddenValues, outputProbabilities);
    }

    private double relu(double value) {
        return Math.max(0.0, value);
    }

    private double reluDerivative(double activatedValue) {
        return activatedValue > 0.0 ? 1.0 : 0.0;
    }

    private double[] softmax(double[] logits) {
        double max = logits[0];

        for (double logit : logits) {
            if (logit > max) {
                max = logit;
            }
        }

        double sum = 0.0;
        double[] expValues = new double[logits.length];

        for (int i = 0; i < logits.length; i++) {
            expValues[i] = Math.exp(logits[i] - max);
            sum += expValues[i];
        }

        double[] probabilities = new double[logits.length];

        for (int i = 0; i < logits.length; i++) {
            probabilities[i] = expValues[i] / sum;
        }

        return probabilities;
    }

    private static class ForwardPass {
        private final double[] hiddenValues;
        private final double[] outputProbabilities;

        private ForwardPass(double[] hiddenValues, double[] outputProbabilities) {
            this.hiddenValues = hiddenValues;
            this.outputProbabilities = outputProbabilities;
        }
    }
}