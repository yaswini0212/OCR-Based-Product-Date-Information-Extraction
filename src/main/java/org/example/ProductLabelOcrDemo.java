package org.example;

import org.example.image.ImagePreprocessor;
import org.example.ml.SimpleNeuralNetwork;
import org.example.ocr.CharacterSegmenter;
import org.example.ocr.ProductLabelPostProcessor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.List;

public class ProductLabelOcrDemo {
    public static void main(String[] args) throws Exception {
        File modelFile = new File("models/product-label-character-model.bin");
        File labelsFile = new File("models/product-label-character-labels.txt");

        SimpleNeuralNetwork network = SimpleNeuralNetwork.load(modelFile);
        List<String> labels = Files.readAllLines(labelsFile.toPath());

        CharacterSegmenter segmenter = new CharacterSegmenter();
        ProductLabelPostProcessor postProcessor = new ProductLabelPostProcessor();

        DemoCase[] demoCases = {
                new DemoCase(
                        "samples/product-label-text/EXP_colon_12_slash_2026_Arial_20.png",
                        "EXP:12/2026"
                ),
                new DemoCase(
                        "samples/product-label-text/MFG_colon_06_dash_2024_Arial_20.png",
                        "MFG:06-2024"
                ),
                new DemoCase(
                        "samples/product-label-text/BATCH_colon_A123_Arial_20.png",
                        "BATCH:A123"
                ),
                new DemoCase(
                        "samples/product-label-text/LOT_colon_58K9_Arial_20.png",
                        "LOT:58K9"
                )
        };

        System.out.println("Product Label OCR Demo");
        System.out.println();

        int exactMatches = 0;

        for (DemoCase demoCase : demoCases) {
            OcrResult result = readText(
                    new File(demoCase.imagePath()),
                    network,
                    labels,
                    segmenter,
                    postProcessor
            );

            boolean match = result.correctedText().equals(demoCase.expectedText());

            if (match) {
                exactMatches++;
            }

            System.out.println("Image: " + new File(demoCase.imagePath()).getName());
            System.out.println("Expected:  " + demoCase.expectedText());
            System.out.println("Raw OCR:   " + result.rawText());
            System.out.println("Corrected: " + result.correctedText());
            System.out.println("Match:     " + (match ? "YES" : "NO"));
            System.out.println();
        }

        System.out.println("Exact matches: " + exactMatches + "/" + demoCases.length);
    }

    private static OcrResult readText(
            File imageFile,
            SimpleNeuralNetwork network,
            List<String> labels,
            CharacterSegmenter segmenter,
            ProductLabelPostProcessor postProcessor
    ) throws Exception {
        BufferedImage textImage = ImageIO.read(imageFile);
        List<BufferedImage> characterImages = segmenter.segmentCharacters(textImage);

        StringBuilder rawResult = new StringBuilder();

        for (BufferedImage characterImage : characterImages) {
            double[] input = imageToInputArray(characterImage);
            int predictedIndex = network.predictClass(input);

            String predictedLabel = labels.get(predictedIndex);
            String predictedCharacter = convertLabelToCharacter(predictedLabel);

            rawResult.append(predictedCharacter);
        }

        String rawText = rawResult.toString();
        String correctedText = postProcessor.correct(rawText);

        return new OcrResult(rawText, correctedText);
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

    private record DemoCase(String imagePath, String expectedText) {
    }

    private record OcrResult(String rawText, String correctedText) {
    }
}