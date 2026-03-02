package com.example.idv.mrz;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.idv.support.Td3Mrz;
import org.junit.jupiter.api.Test;

class CheckDigitsTest {

    @Test
    void computesCheckDigits() {
        assertThat(CheckDigits.compute("YT8305LM2")).isEqualTo(4);
        assertThat(CheckDigits.compute("900412")).isEqualTo(6);
        assertThat(CheckDigits.compute("<<<<<<")).isZero();
    }

    @Test
    void acceptsLine2WithValidCheckDigits() {
        assertThat(CheckDigits.failedChecks(Td3Mrz.passport().line2())).isEmpty();
    }

    @Test
    void detectsWrongDocumentNumberCheckDigit() {
        String line2 = withWrongDigitAt(Td3Mrz.passport().line2(), 9);

        assertThat(CheckDigits.failedChecks(line2)).contains(CheckDigitField.DOCUMENT_NUMBER);
    }

    private static String withWrongDigitAt(String line, int index) {
        char wrong = (char) ('0' + (line.charAt(index) - '0' + 1) % 10);
        return line.substring(0, index) + wrong + line.substring(index + 1);
    }
}
