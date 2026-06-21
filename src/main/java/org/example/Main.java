package org.example;

import org.example.image.ImagePreprocessor;
import org.example.ml.SimpleNeuralNetwork;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;


public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("SINGLE IMAGE PREDICTION VERSION");

        File modelFile = new File("models/ocr-model.bin");
        File labelsFile = new File("models/labels.txt");
        File imageFile = new File("dataset/generated/digit_0/digit_0_Arial_10_bold_v0.png");

        SimpleNeuralNetwork network = SimpleNeuralNetwork.load(modelFile);
        List<String> labels = Files.readAllLines(labelsFile.toPath());

        ImagePreprocessor preprocessor = new ImagePreprocessor();
        double[] input = preprocessor.loadAsInputArray(imageFile);

        int predictedIndex = network.predictClass(input);
        String predictedLabel = labels.get(predictedIndex);
        String predictedCharacter = convertLabelToCharacter(predictedLabel);

        System.out.println("Image file: " + imageFile.getName());
        System.out.println("Predicted label index: " + predictedIndex);
        System.out.println("Predicted label name: " + predictedLabel);
        System.out.println("Predicted character: " + predictedCharacter);
    }

    private static String convertLabelToCharacter(String label) {
        if (label.startsWith("upper_")) {
            return label.substring("upper_".length());
        }

        if (label.startsWith("lower_")) {
            return label.substring("lower_".length());
        }

        if (label.startsWith("digit_")) {
            return label.substring("digit_".length());
        }

        return "?";
    }
}