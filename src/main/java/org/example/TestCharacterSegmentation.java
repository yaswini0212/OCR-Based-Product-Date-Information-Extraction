package org.example;

import org.example.ocr.CharacterSegmenter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

public class TestCharacterSegmentation {
    public static void main(String[] args) throws Exception {
        File inputFile = new File("samples/product-label-text/EXP_colon_12_slash_2026_Arial_20.png");
        File outputFolder = new File("outputs/segmented-characters");

        if (!inputFile.exists()) {
            System.out.println("Input image not found:");
            System.out.println(inputFile.getAbsolutePath());
            return;
        }

        if (!outputFolder.exists()) {
            outputFolder.mkdirs();
        }

        BufferedImage textImage = ImageIO.read(inputFile);

        CharacterSegmenter segmenter = new CharacterSegmenter();
        List<BufferedImage> characters = segmenter.segmentCharacters(textImage);

        System.out.println("Input image: " + inputFile.getName());
        System.out.println("Characters found: " + characters.size());

        for (int i = 0; i < characters.size(); i++) {
            File outputFile = new File(outputFolder, "char_" + i + ".png");
            ImageIO.write(characters.get(i), "png", outputFile);
            System.out.println("Saved: " + outputFile.getAbsolutePath());
        }
    }
}