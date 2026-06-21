package org.example;

import org.example.image.ImagePreprocessor;
import org.example.ml.SimpleNeuralNetwork;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public class PredictProductLabelCharacter {
    public static void main(String[] args) throws IOException {
        File modelFile = new File("models/product-label-character-model.bin");
        File labelsFile = new File("models/product-label-character-labels.txt");

        File imageFile = new File("dataset/product-label-characters/symbol_slash/symbol_slash_Arial_20_plain_v0.png");

        if (!modelFile.exists()) {
            System.out.println("Model file not found:");
            System.out.println(modelFile.getAbsolutePath());
            return;
        }

        if (!labelsFile.exists()) {
            System.out.println("Labels file not found:");
            System.out.println(labelsFile.getAbsolutePath());
            return;
        }

        if (!imageFile.exists()) {
            System.out.println("Image file not found:");
            System.out.println(imageFile.getAbsolutePath());
            return;
        }

        SimpleNeuralNetwork network = SimpleNeuralNetwork.load(modelFile);
        List<String> labels = Files.readAllLines(labelsFile.toPath());

        ImagePreprocessor preprocessor = new ImagePreprocessor();
        double[] input = preprocessor.loadAsInputArray(imageFile);

        int predictedIndex = network.predictClass(input);
        String predictedLabel = labels.get(predictedIndex);
        String predictedCharacter = convertLabelToCharacter(predictedLabel);

        System.out.println("Product-label character OCR prediction");
        System.out.println();
        System.out.println("Image file: " + imageFile.getName());
        System.out.println("Predicted label index: " + predictedIndex);
        System.out.println("Predicted label name: " + predictedLabel);
        System.out.println("Predicted character: " + predictedCharacter);
    }

    private static String convertLabelToCharacter(String label) {
        if (label.startsWith("upper_")) {
            return label.substring("upper_".length());
        }

        if (label.startsWith("digit_")) {
            return label.substring("digit_".length());
        }

        if (label.equals("symbol_slash")) {
            return "/";
        }

        if (label.equals("symbol_dash")) {
            return "-";
        }

        if (label.equals("symbol_colon")) {
            return ":";
        }

        return "?";
    }
}