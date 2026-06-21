package org.example.service;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProductLabelInfoExtractor {
    public ProductLabelInfo extract(String text) {
        String normalized = text.trim();

        Optional<ProductDate> expiryDate = extractExpiryDate(normalized);
        Optional<ProductDate> manufacturingDate = extractManufacturingDate(normalized);
        Optional<Integer> bestBeforeMonths = extractBestBeforeMonths(normalized);
        Optional<Integer> useByMonths = extractUseByMonths(normalized);

        return new ProductLabelInfo(
                normalized,
                expiryDate.orElse(null),
                manufacturingDate.orElse(null),
                bestBeforeMonths.orElse(null),
                useByMonths.orElse(null)
        );
    }

    private Optional<ProductDate> extractExpiryDate(String text) {
        Pattern pattern = Pattern.compile(
                "(?i)(exp|expiry|expiry date|use before|use by)\\s*:?\\s*(\\d{1,2})[/-](\\d{2,4})"
        );

        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            int month = Integer.parseInt(matcher.group(2));
            int year = normalizeYear(matcher.group(3));

            return Optional.of(new ProductDate(month, year));
        }

        return Optional.empty();
    }

    private Optional<ProductDate> extractManufacturingDate(String text) {
        Pattern pattern = Pattern.compile(
                "(?i)(mfg|mfg date|manufacturing date|manufactured date|manufactured on)\\s*:?\\s*(\\d{1,2})[/-](\\d{2,4})"
        );

        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            int month = Integer.parseInt(matcher.group(2));
            int year = normalizeYear(matcher.group(3));

            return Optional.of(new ProductDate(month, year));
        }

        return Optional.empty();
    }

    private Optional<Integer> extractBestBeforeMonths(String text) {
        Pattern pattern = Pattern.compile(
                "(?i)(best before)\\s*:?\\s*(\\d{1,2})\\s*(months|month)"
        );

        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            return Optional.of(Integer.parseInt(matcher.group(2)));
        }

        return Optional.empty();
    }

    private Optional<Integer> extractUseByMonths(String text) {
        Pattern pattern = Pattern.compile(
                "(?i)(use by)\\s*:?\\s*(\\d{1,2})\\s*(months|month)"
        );

        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            return Optional.of(Integer.parseInt(matcher.group(2)));
        }

        return Optional.empty();
    }

    private int normalizeYear(String yearText) {
        int year = Integer.parseInt(yearText);

        if (yearText.length() == 2) {
            return 2000 + year;
        }

        return year;
    }

    public record ProductLabelInfo(
            String rawText,
            ProductDate expiryDate,
            ProductDate manufacturingDate,
            Integer bestBeforeMonths,
            Integer useByMonths
    ) {
    }

    public record ProductDate(int month, int year) {
    }
}