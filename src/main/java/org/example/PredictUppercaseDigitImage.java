package org.example;

import org.example.image.ImagePreprocessor;
import org.example.ml.SimpleNeuralNetwork;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public class PredictUppercaseDigitImage {
    public static void main(String[] args) throws IOException {
        File modelFile = new File("models/uppercase-digit-model.bin");
        File labelsFile = new File("models/uppercase-digit-labels.txt");

        File imageFile = new File("dataset/generated-uppercase-digits/upper_P/upper_P_Calibri_11_italic_v4.png");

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

        System.out.println("Uppercase + Digit OCR prediction");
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

        return "?";
    }
}