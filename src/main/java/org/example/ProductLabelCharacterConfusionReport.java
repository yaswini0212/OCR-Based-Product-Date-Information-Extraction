package org.example;

import org.example.dataset.DatasetScanner;
import org.example.dataset.TrainingSample;
import org.example.image.ImagePreprocessor;
import org.example.ml.SimpleNeuralNetwork;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class ProductLabelCharacterConfusionReport {
    public static void main(String[] args) throws IOException {
        File datasetRoot = new File("dataset/product-label-characters");
        File modelFile = new File("models/product-label-character-model.bin");

        DatasetScanner scanner = new DatasetScanner(datasetRoot);
        scanner.scan();

        List<String> labels = scanner.getLabelNames();
        List<TrainingSample> allSamples = new ArrayList<>(scanner.getSamples());

        Collections.shuffle(allSamples, new Random(42));

        int splitIndex = (int) (allSamples.size() * 0.8);
        List<TrainingSample> testSamples = new ArrayList<>(allSamples.subList(splitIndex, allSamples.size()));

        SimpleNeuralNetwork network = SimpleNeuralNetwork.load(modelFile);
        ImagePreprocessor preprocessor = new ImagePreprocessor();

        int labelCount = labels.size();
        int[][] confusionMatrix = new int[labelCount][labelCount];

        int correct = 0;

        for (TrainingSample sample : testSamples) {
            double[] input = preprocessor.loadAsInputArray(sample.getImageFile());

            int actual = sample.getLabelIndex();
            int predicted = network.predictClass(input);

            confusionMatrix[actual][predicted]++;

            if (actual == predicted) {
                correct++;
            }
        }

        double accuracy = correct * 100.0 / testSamples.size();

        System.out.println("Product Label Character Confusion Report");
        System.out.println();
        System.out.println("Test samples: " + testSamples.size());
        System.out.printf("Accuracy: %.2f%%%n", accuracy);
        System.out.println();

        printSymbolAccuracy(labels, confusionMatrix);
        System.out.println();
        printWorstLabelAccuracies(labels, confusionMatrix);
        System.out.println();
        printTopConfusions(labels, confusionMatrix);
    }

    private static void printSymbolAccuracy(List<String> labels, int[][] confusionMatrix) {
        System.out.println("Symbol accuracies:");

        printOneLabelAccuracy("symbol_slash", labels, confusionMatrix);
        printOneLabelAccuracy("symbol_dash", labels, confusionMatrix);
        printOneLabelAccuracy("symbol_colon", labels, confusionMatrix);
    }

    private static void printOneLabelAccuracy(String labelName, List<String> labels, int[][] confusionMatrix) {
        int index = labels.indexOf(labelName);

        if (index < 0) {
            System.out.println(labelName + " not found");
            return;
        }

        int total = 0;
        int correct = confusionMatrix[index][index];

        for (int predicted = 0; predicted < labels.size(); predicted++) {
            total += confusionMatrix[index][predicted];
        }

        double accuracy = total == 0 ? 0.0 : correct * 100.0 / total;

        System.out.printf(
                "%-13s accuracy=%6.2f%% correct=%4d total=%4d%n",
                labelName,
                accuracy,
                correct,
                total
        );
    }

    private static void printWorstLabelAccuracies(List<String> labels, int[][] confusionMatrix) {
        List<LabelAccuracy> labelAccuracies = new ArrayList<>();

        for (int actual = 0; actual < labels.size(); actual++) {
            int total = 0;
            int correct = confusionMatrix[actual][actual];

            for (int predicted = 0; predicted < labels.size(); predicted++) {
                total += confusionMatrix[actual][predicted];
            }

            double accuracy = total == 0 ? 0.0 : correct * 100.0 / total;

            labelAccuracies.add(new LabelAccuracy(labels.get(actual), total, correct, accuracy));
        }

        labelAccuracies.sort(Comparator.comparingDouble(LabelAccuracy::accuracy));

        System.out.println("Worst label accuracies:");

        for (int i = 0; i < Math.min(15, labelAccuracies.size()); i++) {
            LabelAccuracy item = labelAccuracies.get(i);

            System.out.printf(
                    "%-13s accuracy=%6.2f%% correct=%4d total=%4d%n",
                    item.labelName(),
                    item.accuracy(),
                    item.correct(),
                    item.total()
            );
        }
    }

    private static void printTopConfusions(List<String> labels, int[][] confusionMatrix) {
        List<ConfusionItem> confusions = new ArrayList<>();

        for (int actual = 0; actual < labels.size(); actual++) {
            for (int predicted = 0; predicted < labels.size(); predicted++) {
                if (actual == predicted) {
                    continue;
                }

                int count = confusionMatrix[actual][predicted];

                if (count > 0) {
                    confusions.add(new ConfusionItem(labels.get(actual), labels.get(predicted), count));
                }
            }
        }

        confusions.sort(Comparator.comparingInt(ConfusionItem::count).reversed());

        System.out.println("Top confusions:");

        for (int i = 0; i < Math.min(20, confusions.size()); i++) {
            ConfusionItem item = confusions.get(i);

            System.out.printf(
                    "%-13s predicted as %-13s count=%4d%n",
                    item.actualLabel(),
                    item.predictedLabel(),
                    item.count()
            );
        }
    }

    private record LabelAccuracy(String labelName, int total, int correct, double accuracy) {
    }

    private record ConfusionItem(String actualLabel, String predictedLabel, int count) {
    }
}