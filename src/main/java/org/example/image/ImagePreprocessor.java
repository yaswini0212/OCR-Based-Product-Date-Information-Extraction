package org.example.image;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImagePreprocessor {
    public static final int IMAGE_WIDTH = 64;
    public static final int IMAGE_HEIGHT = 64;
    public static final int INPUT_SIZE = IMAGE_WIDTH * IMAGE_HEIGHT;

    public double[] loadAsInputArray(File imageFile) {
        try {
            BufferedImage image = ImageIO.read(imageFile);

            if (image == null) {
                throw new IllegalArgumentException("Could not read image: " + imageFile.getAbsolutePath());
            }

            if (image.getWidth() != IMAGE_WIDTH || image.getHeight() != IMAGE_HEIGHT) {
                throw new IllegalArgumentException(
                        "Expected 64x64 image but got "
                                + image.getWidth()
                                + "x"
                                + image.getHeight()
                                + ": "
                                + imageFile.getAbsolutePath()
                );
            }

            return imageToInputArray(image);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load image: " + imageFile.getAbsolutePath(), e);
        }
    }

    private double[] imageToInputArray(BufferedImage image) {
        double[] input = new double[INPUT_SIZE];

        int index = 0;

        for (int y = 0; y < IMAGE_HEIGHT; y++) {
            for (int x = 0; x < IMAGE_WIDTH; x++) {
                int gray = image.getRaster().getSample(x, y, 0);

                double normalized = 1.0 - (gray / 255.0);

                input[index] = normalized;
                index++;
            }
        }

        return input;
    }

    public void printAsciiPreview(double[] pixels) {
        for (int y = 0; y < IMAGE_HEIGHT; y += 2) {
            for (int x = 0; x < IMAGE_WIDTH; x++) {
                double value = pixels[y * IMAGE_WIDTH + x];

                if (value > 0.70) {
                    System.out.print("#");
                } else if (value > 0.35) {
                    System.out.print("+");
                } else if (value > 0.15) {
                    System.out.print(".");
                } else {
                    System.out.print(" ");
                }
            }

            System.out.println();
        }
    }
}