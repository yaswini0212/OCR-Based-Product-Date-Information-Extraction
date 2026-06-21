package org.example.service;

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

public class ProductLabelOcrService {
    private final SimpleNeuralNetwork network;
    private final List<String> labels;
    private final CharacterSegmenter segmenter;
    private final ProductLabelPostProcessor postProcessor;

    public ProductLabelOcrService() throws IOException {
        File modelFile = new File("models/mixed-product-label-model.bin");
        File labelsFile = new File("models/mixed-product-label-labels.txt");

        this.network = SimpleNeuralNetwork.load(modelFile);
        this.labels = Files.readAllLines(labelsFile.toPath());
        this.segmenter = new CharacterSegmenter();
        this.postProcessor = new ProductLabelPostProcessor();
    }

    public String readText(File imageFile) throws IOException {
        BufferedImage textImage = ImageIO.read(imageFile);

        if (textImage == null) {
            throw new IllegalArgumentException("Could not read image: " + imageFile.getAbsolutePath());
        }

        List<CharacterSegmenter.SegmentToken> tokens = segmenter.segmentWithSpaces(textImage);

        StringBuilder rawResult = new StringBuilder();

        for (CharacterSegmenter.SegmentToken token : tokens) {
            if (token.isSpace()) {
                rawResult.append(" ");
                continue;
            }

            double[] input = imageToInputArray(token.image());
            int predictedIndex = network.predictClass(input);

            String predictedLabel = labels.get(predictedIndex);
            String predictedCharacter = convertLabelToCharacter(predictedLabel);

            rawResult.append(predictedCharacter);
        }

        return postProcessor.correct(rawResult.toString());
    }

    public String readRawText(File imageFile) throws IOException {
        BufferedImage textImage = ImageIO.read(imageFile);

        if (textImage == null) {
            throw new IllegalArgumentException("Could not read image: " + imageFile.getAbsolutePath());
        }

        List<CharacterSegmenter.SegmentToken> tokens = segmenter.segmentWithSpaces(textImage);

        StringBuilder rawResult = new StringBuilder();

        for (CharacterSegmenter.SegmentToken token : tokens) {
            if (token.isSpace()) {
                rawResult.append(" ");
                continue;
            }

            double[] input = imageToInputArray(token.image());
            int predictedIndex = network.predictClass(input);

            String predictedLabel = labels.get(predictedIndex);
            String predictedCharacter = convertLabelToCharacter(predictedLabel);

            rawResult.append(predictedCharacter);
        }

        return rawResult.toString();
    }

    private double[] imageToInputArray(BufferedImage image) {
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

    private String convertLabelToCharacter(String label) {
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