package org.example;

import org.example.dataset.DatasetScanner;
import org.example.dataset.TrainingSample;
import org.example.image.ImagePreprocessor;
import org.example.ml.SimpleNeuralNetwork;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class TrainProductLabelCharacterModel {
    public static void main(String[] args) throws IOException {
        File datasetRoot = new File("dataset/product-label-characters");
        File modelFile = new File("models/product-label-character-model.bin");
        File labelsFile = new File("models/product-label-character-labels.txt");

        DatasetScanner scanner = new DatasetScanner(datasetRoot);
        scanner.scan();

        List<String> labels = scanner.getLabelNames();
        List<TrainingSample> allSamples = new ArrayList<>(scanner.getSamples());

        ImagePreprocessor preprocessor = new ImagePreprocessor();

        Collections.shuffle(allSamples, new Random(42));

        int splitIndex = (int) (allSamples.size() * 0.8);

        List<TrainingSample> trainingSamples = new ArrayList<>(allSamples.subList(0, splitIndex));
        List<TrainingSample> testSamples = new ArrayList<>(allSamples.subList(splitIndex, allSamples.size()));

        SimpleNeuralNetwork network = new SimpleNeuralNetwork(
                ImagePreprocessor.INPUT_SIZE,
                256,
                labels.size()
        );

        System.out.println("Product Label Character Model Training");
        System.out.println();
        System.out.println("Labels found: " + labels.size());
        System.out.println("Total samples: " + allSamples.size());
        System.out.println("Training samples: " + trainingSamples.size());
        System.out.println("Test samples: " + testSamples.size());
        System.out.println();

        int epochs = 10;
        double learningRate = 0.006;
        Random random = new Random(100);

        double bestTestAccuracy = 0.0;

        for (int epoch = 1; epoch <= epochs; epoch++) {
            Collections.shuffle(trainingSamples, random);

            double trainingAccuracy = trainOneEpoch(network, preprocessor, trainingSamples, learningRate);
            double testAccuracy = evaluate(network, preprocessor, testSamples);

            if (testAccuracy > bestTestAccuracy) {
                bestTestAccuracy = testAccuracy;
            }

            System.out.println("Epoch " + epoch + " complete.");
            System.out.printf("Training accuracy before updates: %.2f%%%n", trainingAccuracy);
            System.out.printf("Test accuracy: %.2f%%%n", testAccuracy);
            System.out.printf("Best test accuracy so far: %.2f%%%n", bestTestAccuracy);
            System.out.println();
        }

        saveLabels(labels, labelsFile);
        network.save(modelFile);

        System.out.println("Training complete.");
        System.out.printf("Best test accuracy: %.2f%%%n", bestTestAccuracy);
        System.out.println("Model saved to: " + modelFile.getAbsolutePath());
        System.out.println("Labels saved to: " + labelsFile.getAbsolutePath());
    }

    private static double trainOneEpoch(
            SimpleNeuralNetwork network,
            ImagePreprocessor preprocessor,
            List<TrainingSample> trainingSamples,
            double learningRate
    ) {
        int correct = 0;
        int total = 0;

        for (TrainingSample sample : trainingSamples) {
            double[] input = preprocessor.loadAsInputArray(sample.getImageFile());

            int predictedBeforeTraining = network.predictClass(input);

            if (predictedBeforeTraining == sample.getLabelIndex()) {
                correct++;
            }

            network.train(input, sample.getLabelIndex(), learningRate);
            total++;
        }

        return (correct * 100.0) / total;
    }

    private static double evaluate(
            SimpleNeuralNetwork network,
            ImagePreprocessor preprocessor,
            List<TrainingSample> samples
    ) {
        int correct = 0;

        for (TrainingSample sample : samples) {
            double[] input = preprocessor.loadAsInputArray(sample.getImageFile());
            int predicted = network.predictClass(input);

            if (predicted == sample.getLabelIndex()) {
                correct++;
            }
        }

        return (correct * 100.0) / samples.size();
    }

    private static void saveLabels(List<String> labels, File labelsFile) throws IOException {
        File parent = labelsFile.getParentFile();

        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (PrintWriter writer = new PrintWriter(labelsFile)) {
            for (String label : labels) {
                writer.println(label);
            }
        }
    }
}