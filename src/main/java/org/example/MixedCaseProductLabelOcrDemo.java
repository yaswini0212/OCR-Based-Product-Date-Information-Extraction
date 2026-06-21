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

public class MixedCaseProductLabelOcrDemo {
    public static void main(String[] args) throws Exception {
        File modelFile = new File("models/mixed-product-label-model.bin");
        File labelsFile = new File("models/mixed-product-label-labels.txt");

        SimpleNeuralNetwork network = SimpleNeuralNetwork.load(modelFile);
        List<String> labels = Files.readAllLines(labelsFile.toPath());

        CharacterSegmenter segmenter = new CharacterSegmenter();
        ProductLabelPostProcessor postProcessor = new ProductLabelPostProcessor();

        DemoCase[] demoCases = {
                new DemoCase(
                        "samples/product-label-text/Exp_colon_12_slash_2026_Arial_20.png",
                        "EXP:12/2026"
                ),
                new DemoCase(
                        "samples/product-label-text/Expiry_space_Date_colon_12_slash_2026_Arial_20.png",
                        "Expiry date:12/2026"
                ),
                new DemoCase(
                        "samples/product-label-text/Mfg_space_Date_colon_06_dash_2024_Arial_20.png",
                        "Mfg date:06/2024"
                ),
                new DemoCase(
                        "samples/product-label-text/Manufacturing_space_date_colon_6_slash_2024_Arial_20.png",
                        "manufacturing date:6/2024"
                ),
                new DemoCase(
                        "samples/product-label-text/Manufacturing_space_Date_colon_1_dash_2_dash_26_Arial_20.png",
                        "manufacturing date:1-2-26"
                ),
                new DemoCase(
                        "samples/product-label-text/Best_space_Before_colon_6_space_Months_Arial_20.png",
                        "Best Before:6 months"
                ),
                new DemoCase(
                        "samples/product-label-text/Use_space_by_space_24_space_months_space_from_space_the_space_date_space_of_space_manufacturing_Arial_20.png",
                        "Use by 24 months from the date of manufacturing"
                )
        };

        System.out.println("Mixed-case Product Label OCR Demo");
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

    private record DemoCase(String imagePath, String expectedText) {
    }

    private record OcrResult(String rawText, String correctedText) {
    }
}