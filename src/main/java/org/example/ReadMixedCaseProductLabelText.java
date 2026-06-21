package org.example;

import org.example.image.ImagePreprocessor;
import org.example.ml.SimpleNeuralNetwork;
import org.example.ocr.CharacterSegmenter;
import org.example.ocr.ProductLabelPostProcessor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public class ReadMixedCaseProductLabelText {
    public static void main(String[] args) throws IOException {
        File inputFile = new File("samples/product-label-text/Use_space_by_space_24_space_months_space_from_space_the_space_date_space_of_space_manufacturing_Arial_20.png");
        File modelFile = new File("models/mixed-product-label-model.bin");
        File labelsFile = new File("models/mixed-product-label-labels.txt");

        if (!inputFile.exists()) {
            System.out.println("Input image not found:");
            System.out.println(inputFile.getAbsolutePath());
            return;
        }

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

        BufferedImage textImage = ImageIO.read(inputFile);

        CharacterSegmenter segmenter = new CharacterSegmenter();
        List<CharacterSegmenter.SegmentToken> tokens = segmenter.segmentWithSpaces(textImage);

        SimpleNeuralNetwork network = SimpleNeuralNetwork.load(modelFile);
        List<String> labels = Files.readAllLines(labelsFile.toPath());

        StringBuilder result = new StringBuilder();

        System.out.println("Reading mixed-case product-label text image");
        System.out.println();
        System.out.println("Input image: " + inputFile.getName());
        System.out.println("Segments found: " + tokens.size());
        System.out.println();

        int characterIndex = 0;

        for (CharacterSegmenter.SegmentToken token : tokens) {
            if (token.isSpace()) {
                result.append(" ");
                System.out.println("Space detected");
                continue;
            }

            double[] input = imageToInputArray(token.image());
            int predictedIndex = network.predictClass(input);

            String predictedLabel = labels.get(predictedIndex);
            String predictedCharacter = convertLabelToCharacter(predictedLabel);

            result.append(predictedCharacter);

            System.out.println(
                    "Character "
                            + characterIndex
                            + " -> "
                            + predictedLabel
                            + " -> "
                            + predictedCharacter
            );

            characterIndex++;
        }

        String rawResult = result.toString();

        ProductLabelPostProcessor postProcessor = new ProductLabelPostProcessor();
        String correctedResult = postProcessor.correct(rawResult);

        System.out.println();
        System.out.println("Raw OCR result: " + rawResult);
        System.out.println("Corrected OCR result: " + correctedResult);
    }

    private static double[] imageToInputArray(BufferedImage image) {
        int width = ImagePreprocessor.IMAGE_WIDTH;
        int height = ImagePreprocessor.IMAGE_HEIGHT;

        double[] input = new double[ImagePreprocessor.INPUT_SIZE];

        int index = 0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int gray = image.getRaster().getSample(x, y, 0);
                double normalized = 1.0 - (gray / 255.0);
                input[index] = normalized;
                index++;
            }
        }

        return input;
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

        if (label.equals("symbol_slash")) {
            return "/";
        }

        if (label.equals("symbol_dash")) {
            return "-";
        }

        if (label.equals("symbol_colon")) {
            return ":";
        }

        if (label.equals("symbol_dot")) {
            return ".";
        }

        return "?";
    }
}