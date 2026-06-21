package org.example;

import org.example.service.ProductLabelInfoExtractor;
import org.example.service.ProductLabelInfoExtractor.ProductLabelInfo;

public class TestProductLabelInfoExtractor {
    public static void main(String[] args) {
        ProductLabelInfoExtractor extractor = new ProductLabelInfoExtractor();

        String[] examples = {
                "Expiry date:12/2026",
                "Mfg Date:06/2024",
                "Manufacturing date:6/2024",
                "Best Before:6 months",
                "Use by 24 months from the date of manufacturing"
        };

        for (String example : examples) {
            ProductLabelInfo info = extractor.extract(example);

            System.out.println("Input: " + example);
            System.out.println("Expiry date: " + info.expiryDate());
            System.out.println("Manufacturing date: " + info.manufacturingDate());
            System.out.println("Best-before months: " + info.bestBeforeMonths());
            System.out.println("Use-by months: " + info.useByMonths());
            System.out.println();
        }
    }
}