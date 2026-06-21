package org.example;

import org.example.service.ProductLabelInfoExtractor;
import org.example.service.ProductLabelInfoExtractor.ProductLabelInfo;
import org.example.service.ProductLabelOcrService;

import java.io.File;

public class InventoryOcrIntegrationDemo {
    public static void main(String[] args) throws Exception {
        ProductLabelOcrService ocrService = new ProductLabelOcrService();
        ProductLabelInfoExtractor extractor = new ProductLabelInfoExtractor();

        File imageFile = new File("samples/product-label-text/Use_space_by_space_24_space_months_space_from_space_the_space_date_space_of_space_manufacturing_Arial_20.png");

        String rawText = ocrService.readRawText(imageFile);
        String correctedText = ocrService.readText(imageFile);

        ProductLabelInfo info = extractor.extract(correctedText);

        System.out.println("Inventory OCR Integration Demo");
        System.out.println();
        System.out.println("Image file: " + imageFile.getName());
        System.out.println("Raw OCR text: " + rawText);
        System.out.println("Corrected OCR text: " + correctedText);
        System.out.println();

        System.out.println("Inventory-ready extracted fields:");
        System.out.println("Expiry date: " + info.expiryDate());
        System.out.println("Manufacturing date: " + info.manufacturingDate());
        System.out.println("Best-before months: " + info.bestBeforeMonths());
        System.out.println("Use-by months: " + info.useByMonths());
    }
}