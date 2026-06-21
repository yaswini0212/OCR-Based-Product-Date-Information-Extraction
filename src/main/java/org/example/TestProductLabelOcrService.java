package org.example;

import org.example.service.ProductLabelOcrService;

import java.io.File;

public class TestProductLabelOcrService {
    public static void main(String[] args) throws Exception {
        ProductLabelOcrService ocrService = new ProductLabelOcrService();

        File imageFile = new File("samples/product-label-text/Use_space_by_space_24_space_months_space_from_space_the_space_date_space_of_space_manufacturing_Arial_20.png");

        String rawText = ocrService.readRawText(imageFile);
        String correctedText = ocrService.readText(imageFile);

        System.out.println("Raw OCR text: " + rawText);
        System.out.println("Corrected OCR text: " + correctedText);
    }
}