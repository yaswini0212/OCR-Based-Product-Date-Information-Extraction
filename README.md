# OCR Based Product Date Information Extraction

A Java-based OCR prototype for reading product-label text such as expiry dates, manufacturing dates, best-before information, and use-by duration text from images.

This project was built from scratch as part of an expiry-date and inventory-management system. The OCR module takes a product-label image, recognizes text, corrects common OCR mistakes, and extracts structured inventory-ready information.

## Features

- Synthetic OCR dataset generation
- Support for uppercase and mixed-case product-label text
- Character-level image preprocessing
- Custom neural network implemented in Java
- Model training, saving, and loading
- Character segmentation from full product-label images
- Space detection between words
- OCR post-processing for common mistakes
- Extraction of structured expiry/manufacturing/best-before/use-by information
- Reusable OCR service for integration with an inventory system

## Supported Text Examples

The system is designed to handle product-label text similar to:

```text
Exp:12/2026
Expiry date:12/2026
Expiry Date:12/2026
Mfg Date:06-2024
Manufacturing date:6/2024
MANUFACTURING DATE:1/2/2026
Manufacturing Date:1-2-26
Best Before:6 Months
BEST BEFORE 5 MONTHS
USE BY 24 MONTHS FROM THE DATE OF MANUFACTURING
Use by 24 months from the date of manufacturing
```

## Technologies Used

- Java 21
- Gradle
- IntelliJ IDEA
- Java AWT / Java2D
- ImageIO
- Custom neural network implementation
- Regex-based product-label information extraction

## OCR Pipeline

```text
Product label image
        |
        v
Image preprocessing
        |
        v
Character segmentation
        |
        v
Character classification model
        |
        v
Raw OCR text
        |
        v
Post-processing correction
        |
        v
Structured inventory fields
```

## Models Trained

### Uppercase + Digit Model

Supported classes:

```text
A-Z
0-9
```

Result:

```text
Test accuracy: 84.84%
```

### Product Label Character Model

Supported classes:

```text
A-Z
0-9
/
-
:
```

Result:

```text
Test accuracy: 84.73%
```

### Mixed-Case Product Label Model

Supported classes:

```text
A-Z
a-z
0-9
/
-
:
.
```

Result:

```text
Test accuracy: 76.15%
```

The mixed-case model is used for recognizing flexible product-label text.

## Example OCR Result

Input image text:

```text
Use by 24 months from the date of manufacturing
```

Raw OCR output:

```text
Use bY 24 mOnths ffOm the date Of manUfaCtUfin9
```

Corrected OCR output:

```text
Use by 24 months from the date of manufacturing
```

Extracted structured field:

```text
Use-by months: 24
```

## Inventory Integration Example

```java
ProductLabelOcrService ocrService = new ProductLabelOcrService();
ProductLabelInfoExtractor extractor = new ProductLabelInfoExtractor();

String correctedText = ocrService.readText(imageFile);
ProductLabelInfo info = extractor.extract(correctedText);
```

Example output:

```text
Corrected OCR text: Use by 24 months from the date of manufacturing
Use-by months: 24
```

## Important Classes

```text
org.example.dataset
    SyntheticDatasetGenerator
    UppercaseDigitDatasetGenerator
    ProductLabelCharacterDatasetGenerator
    MixedCaseProductLabelCharacterDatasetGenerator
    ProductLabelTextImageGenerator
    DatasetScanner
    TrainingSample

org.example.image
    ImagePreprocessor

org.example.ml
    SimpleNeuralNetwork

org.example.ocr
    CharacterSegmenter
    ProductLabelPostProcessor

org.example.service
    ProductLabelOcrService
    ProductLabelInfoExtractor

org.example
    TrainMixedCaseProductLabelModel
    MixedCaseProductLabelOcrDemo
    InventoryOcrIntegrationDemo
```

## Demo Classes

Run these classes to test the project:

```text
MixedCaseProductLabelOcrDemo
InventoryOcrIntegrationDemo
TestProductLabelInfoExtractor
```

## Current Limitations

This is a prototype OCR system, not a production OCR engine.

Limitations:

- Works best on clean printed product-label images
- Real camera images may need additional preprocessing
- Character segmentation assumes reasonably separated text
- Mixed-case OCR is harder and less accurate than uppercase OCR
- Similar characters can be confused, such as:
    - `1 / I / l`
    - `0 / O / o`
    - `5 / S / s`
    - `8 / B`
    - `9 / g`

## Future Improvements

- Add better preprocessing for real product photos
- Add automatic label-region detection
- Improve character segmentation
- Use a CNN-based model for better image recognition
- Add confidence scores
- Add manual confirmation in the inventory app
- Support more date formats and languages
- Integrate directly with the inventory database

## Project Purpose

This OCR module is intended to be part of an expiry-date and inventory-management system. It helps extract product label information from images so that expiry dates, manufacturing dates, and shelf-life information can be stored and tracked automatically.