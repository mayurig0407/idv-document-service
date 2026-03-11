package com.example.idv.mrz;

import java.util.ArrayList;
import java.util.List;

/**
 * Check digits for TD3 line 2 (ICAO 9303 Part 3): character values 0-9, A=10 ... Z=35, '<'=0,
 * multiplied by the repeating weights 7, 3, 1; the check digit is the sum modulo 10.
 */
public final class CheckDigits {

    private static final int[] WEIGHTS = {7, 3, 1};

    private CheckDigits() {
    }

    public static int compute(String field) {
        int sum = 0;
        for (int i = 0; i < field.length(); i++) {
            sum += valueOf(field.charAt(i)) * WEIGHTS[i % WEIGHTS.length];
        }
        return sum % 10;
    }

    public static boolean isValid(String field, char checkDigit) {
        return Character.isDigit(checkDigit) && compute(field) == checkDigit - '0';
    }

    /** Returns the check digits that do not match on a TD3 line 2; empty when all of them match. */
    public static List<CheckDigitField> failedChecks(String line2) {
        List<CheckDigitField> failed = new ArrayList<>();
        if (!isValid(line2.substring(0, 9), line2.charAt(9))) {
            failed.add(CheckDigitField.DOCUMENT_NUMBER);
        }
        if (!isValid(line2.substring(13, 19), line2.charAt(19))) {
            failed.add(CheckDigitField.DATE_OF_BIRTH);
        }
        if (!isValid(line2.substring(21, 27), line2.charAt(27))) {
            failed.add(CheckDigitField.EXPIRY_DATE);
        }
        if (!isOptionalDataValid(line2.substring(28, 42), line2.charAt(42))) {
            failed.add(CheckDigitField.OPTIONAL_DATA);
        }
        if (!isValid(compositeField(line2), line2.charAt(43))) {
            failed.add(CheckDigitField.COMPOSITE);
        }
        return failed;
    }

    /** An optional-data field that holds only filler may carry '<' instead of a check digit. */
    static boolean isOptionalDataValid(String optionalData, char checkDigit) {
        if (optionalData.chars().allMatch(c -> c == '<')) {
            return checkDigit == '<' || checkDigit == '0';
        }
        return isValid(optionalData, checkDigit);
    }

    /** Composite input: document number, date of birth and expiry date, each with its check digit. */
    static String compositeField(String line2) {
        return line2.substring(0, 10) + line2.substring(13, 20) + line2.substring(21, 28);
    }

    private static int valueOf(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'A' && c <= 'Z') {
            return c - 'A' + 10;
        }
        if (c == '<') {
            return 0;
        }
        throw new MrzFormatException("Invalid MRZ character: " + c);
    }
}
