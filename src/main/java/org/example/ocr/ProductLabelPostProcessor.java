package org.example.ocr;

public class ProductLabelPostProcessor {
    public String correct(String rawText) {
        String corrected = rawText;

        corrected = correctDateSeparators(corrected);
        corrected = correctKnownWords(corrected);
        corrected = correctMixedAlphaNumericWords(corrected);
        corrected = correctCommonPhrases(corrected);
        corrected = correctDateMonthAfterPrefix(corrected, "EXP:");
        corrected = correctDateMonthAfterPrefix(corrected, "MFG:");
        corrected = correctDateMonthAfterPrefix(corrected, "EXPIRY DATE:");
        corrected = correctDateMonthAfterPrefix(corrected, "Expiry Date:");
        corrected = correctDateMonthAfterPrefix(corrected, "MFG DATE:");
        corrected = correctDateMonthAfterPrefix(corrected, "Mfg Date:");
        corrected = correctDateMonthAfterPrefix(corrected, "Manufacturing Date:");
        corrected = correctDateMonthAfterPrefix(corrected, "Manufacturing date:");
        corrected = correctDateMonthAfterPrefix(corrected, "MANUFACTURING DATE:");

        return corrected;
    }
    private String correctCommonPhrases(String text) {
        return text
                .replace("USE bY", "Use by")
                .replace("USE BY", "Use by")
                .replace("mOnths", "months")
                .replace("Months", "months")
                .replace("ffOm", "from")
                .replace("From", "from")
                .replace("The", "the")
                .replace("Of", "of")
                .replace("Date", "date")
                .replace("Manufacturing", "manufacturing");
    }
    private String correctMixedAlphaNumericWords(String text) {
        return text
                .replace("Mf9", "Mfg")
                .replace("MF9", "MFG")
                .replace("mF9", "Mfg")
                .replace("mf9", "mfg")
                .replace("Manufacturing9", "Manufacturing")
                .replace("manufacturin9", "manufacturing")
                .replace("manUfaCtUfin9", "manufacturing");

    }
    private String correctDateSeparators(String text) {
        return text
                .replaceAll("(\\d{1,2})[Il|m](\\d{1,2})[Il|m](\\d{2,4})", "$1-$2-$3")
                .replaceAll("(\\d{1,2})[Il|m](\\d{2,4})", "$1/$2");
    }

    private String correctKnownWords(String text) {
        String[] words = text.split("(?=[^A-Za-z])|(?<=[^A-Za-z])");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (word.matches("[A-Za-z]+") && word.length() >= 3) {
                result.append(correctWord(word));
            } else {
                result.append(word);
            }
        }

        return result.toString();
    }

    private String correctWord(String word) {
        String[] knownWords = {
                "EXP",
                "Expiry",
                "Date",
                "MFG",
                "Mfg",
                "Manufacturing",
                "Best",
                "Before",
                "Months",
                "USE",
                "Use",
                "BY",
                "by",
                "From",
                "from",
                "The",
                "the",
                "Of",
                "of"
        };

        String bestWord = word;
        int bestDistance = Integer.MAX_VALUE;

        for (String knownWord : knownWords) {
            int distance = levenshtein(word.toLowerCase(), knownWord.toLowerCase());

            if (distance < bestDistance) {
                bestDistance = distance;
                bestWord = knownWord;
            }
        }

        if (bestDistance <= 2) {
            return bestWord;
        }

        return word;
    }

    private int levenshtein(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];

        for (int i = 0; i <= a.length(); i++) {
            dp[i][0] = i;
        }

        for (int j = 0; j <= b.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;

                dp[i][j] = Math.min(
                        Math.min(
                                dp[i - 1][j] + 1,
                                dp[i][j - 1] + 1
                        ),
                        dp[i - 1][j - 1] + cost
                );
            }
        }

        return dp[a.length()][b.length()];
    }

    private String correctDateMonthAfterPrefix(String text, String prefix) {
        int prefixIndex = text.indexOf(prefix);

        if (prefixIndex < 0) {
            return text;
        }

        int monthStart = prefixIndex + prefix.length();

        if (monthStart + 2 > text.length()) {
            return text;
        }

        String monthText = text.substring(monthStart, monthStart + 2);

        if (!monthText.chars().allMatch(Character::isDigit)) {
            return text;
        }

        int month = Integer.parseInt(monthText);

        if (month >= 1 && month <= 12) {
            return text;
        }

        String correctedMonth = tryCorrectMonth(monthText);

        if (correctedMonth == null) {
            return text;
        }

        return text.substring(0, monthStart)
                + correctedMonth
                + text.substring(monthStart + 2);
    }

    private String tryCorrectMonth(String monthText) {
        String[] candidates = {
                monthText,
                replaceAt(monthText, 0, '1'),
                replaceAt(monthText, 0, '0'),
                replaceAt(monthText, 1, '1'),
                replaceAt(monthText, 1, '2')
        };

        for (String candidate : candidates) {
            int month = Integer.parseInt(candidate);

            if (month >= 1 && month <= 12) {
                return candidate;
            }
        }

        return null;
    }

    private String replaceAt(String text, int index, char replacement) {
        char[] chars = text.toCharArray();
        chars[index] = replacement;
        return new String(chars);
    }
}