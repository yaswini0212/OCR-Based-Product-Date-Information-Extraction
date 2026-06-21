package org.example.ocr;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class CharacterSegmenter {
    private static final int DARK_THRESHOLD = 180;
    private static final int OUTPUT_SIZE = 64;
    private static final int WORD_GAP_THRESHOLD = 18;

    public List<BufferedImage> segmentCharacters(BufferedImage textImage) {
        List<SegmentToken> tokens = segmentWithSpaces(textImage);
        List<BufferedImage> characters = new ArrayList<>();

        for (SegmentToken token : tokens) {
            if (!token.isSpace()) {
                characters.add(token.image());
            }
        }

        return characters;
    }

    public List<SegmentToken> segmentWithSpaces(BufferedImage textImage) {
        List<Range> characterRanges = findCharacterRanges(textImage);
        List<SegmentToken> tokens = new ArrayList<>();

        for (int i = 0; i < characterRanges.size(); i++) {
            Range current = characterRanges.get(i);

            if (i > 0) {
                Range previous = characterRanges.get(i - 1);
                int gap = current.startX() - previous.endX();

                if (gap >= WORD_GAP_THRESHOLD) {
                    tokens.add(SegmentToken.space());
                }
            }

            BufferedImage cropped = cropCharacter(textImage, current);
            BufferedImage normalized = normalizeTo64x64(cropped);
            tokens.add(SegmentToken.character(normalized));
        }

        return tokens;
    }

    private List<Range> findCharacterRanges(BufferedImage image) {
        List<Range> ranges = new ArrayList<>();

        boolean insideCharacter = false;
        int startX = 0;
        int emptyColumnCount = 0;

        for (int x = 0; x < image.getWidth(); x++) {
            boolean hasInk = columnHasInk(image, x);

            if (hasInk && !insideCharacter) {
                insideCharacter = true;
                startX = x;
                emptyColumnCount = 0;
            } else if (!hasInk && insideCharacter) {
                emptyColumnCount++;

                if (emptyColumnCount >= 1) {
                    int endX = x - emptyColumnCount;
                    ranges.add(new Range(startX, endX));
                    insideCharacter = false;
                    emptyColumnCount = 0;
                }
            } else if (hasInk) {
                emptyColumnCount = 0;
            }
        }

        if (insideCharacter) {
            ranges.add(new Range(startX, image.getWidth() - 1));
        }

        return ranges;
    }

    private boolean columnHasInk(BufferedImage image, int x) {
        for (int y = 0; y < image.getHeight(); y++) {
            int gray = getGray(image, x, y);

            if (gray < DARK_THRESHOLD) {
                return true;
            }
        }

        return false;
    }

    private BufferedImage cropCharacter(BufferedImage image, Range range) {
        int minY = image.getHeight() - 1;
        int maxY = 0;

        for (int x = range.startX(); x <= range.endX(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                int gray = getGray(image, x, y);

                if (gray < DARK_THRESHOLD) {
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        int padding = 2;

        int x = Math.max(0, range.startX() - padding);
        int y = Math.max(0, minY - padding);
        int width = Math.min(image.getWidth() - x, (range.endX() - range.startX() + 1) + padding * 2);
        int height = Math.min(image.getHeight() - y, (maxY - minY + 1) + padding * 2);

        return image.getSubimage(x, y, width, height);
    }

    private BufferedImage normalizeTo64x64(BufferedImage source) {
        BufferedImage output = new BufferedImage(OUTPUT_SIZE, OUTPUT_SIZE, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = output.createGraphics();

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, OUTPUT_SIZE, OUTPUT_SIZE);

        int targetWidth = Math.min(OUTPUT_SIZE - 10, source.getWidth());
        int targetHeight = Math.min(OUTPUT_SIZE - 10, source.getHeight());

        double scaleX = targetWidth / (double) source.getWidth();
        double scaleY = targetHeight / (double) source.getHeight();
        double scale = Math.min(scaleX, scaleY);

        int scaledWidth = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int scaledHeight = Math.max(1, (int) Math.round(source.getHeight() * scale));

        int x = (OUTPUT_SIZE - scaledWidth) / 2;
        int y = (OUTPUT_SIZE - scaledHeight) / 2;

        g.drawImage(source, x, y, scaledWidth, scaledHeight, null);
        g.dispose();

        return output;
    }

    private int getGray(BufferedImage image, int x, int y) {
        return image.getRaster().getSample(x, y, 0);
    }

    private record Range(int startX, int endX) {
    }

    public record SegmentToken(boolean isSpace, BufferedImage image) {
        public static SegmentToken space() {
            return new SegmentToken(true, null);
        }

        public static SegmentToken character(BufferedImage image) {
            return new SegmentToken(false, image);
        }
    }
}