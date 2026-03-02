package com.example.idv.support;

/**
 * Builds synthetic TD3 passport MRZ lines for tests, with correct check digits.
 *
 * <p>Uses ICAO's fictional issuing state "UTO" (Utopia) and made-up names: never real personal data.
 * Check digits are computed here, independently of production code, straight from ICAO 9303 Part 3.
 */
public final class Td3Mrz {

    private static final int[] WEIGHTS = {7, 3, 1};

    private String issuingState = "UTO";
    private String surname = "MARLOW";
    private String givenNames = "ELENA ROSE";
    private String documentNumber = "YT8305LM2";
    private String nationality = "UTO";
    private String dateOfBirth = "900412";
    private char sex = 'F';
    private String expiryDate = "290918";
    private String optionalData = "";

    private Td3Mrz() {
    }

    public static Td3Mrz passport() {
        return new Td3Mrz();
    }

    public Td3Mrz surname(String value) {
        surname = value;
        return this;
    }

    public Td3Mrz givenNames(String value) {
        givenNames = value;
        return this;
    }

    public Td3Mrz documentNumber(String value) {
        documentNumber = value;
        return this;
    }

    public Td3Mrz dateOfBirth(String yymmdd) {
        dateOfBirth = yymmdd;
        return this;
    }

    public Td3Mrz sex(char value) {
        sex = value;
        return this;
    }

    public Td3Mrz expiryDate(String yymmdd) {
        expiryDate = yymmdd;
        return this;
    }

    /** Personal number or other optional data (positions 29-42 of line 2). */
    public Td3Mrz optionalData(String value) {
        optionalData = value;
        return this;
    }

    public String line1() {
        String names = surname.replace(' ', '<') + "<<" + givenNames.replace(' ', '<');
        return pad("P<" + issuingState + names, 44);
    }

    public String line2() {
        String documentField = pad(documentNumber, 9) + checkDigit(pad(documentNumber, 9));
        String birthField = dateOfBirth + checkDigit(dateOfBirth);
        String expiryField = expiryDate + checkDigit(expiryDate);
        String optionalField = pad(optionalData, 14)
                + (optionalData.isEmpty() ? '<' : checkDigit(pad(optionalData, 14)));
        String composite = documentField + birthField + expiryField + optionalField;
        return documentField + nationality + birthField + sex + expiryField + optionalField
                + checkDigit(composite);
    }

    static char checkDigit(String field) {
        int sum = 0;
        for (int i = 0; i < field.length(); i++) {
            char c = field.charAt(i);
            int value = Character.isDigit(c) ? c - '0' : Character.isLetter(c) ? c - 'A' + 10 : 0;
            sum += value * WEIGHTS[i % 3];
        }
        return (char) ('0' + sum % 10);
    }

    private static String pad(String value, int length) {
        return (value + "<".repeat(length)).substring(0, length);
    }
}
