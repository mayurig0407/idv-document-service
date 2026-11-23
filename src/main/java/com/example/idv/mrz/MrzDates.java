package com.example.idv.mrz;

import java.time.DateTimeException;
import java.time.LocalDate;

/**
 * Reads MRZ dates (YYMMDD). The MRZ stores only two digits of the year,
 * so the century has to be inferred.
 */
public final class MrzDates {

    /** Two-digit years up to and including this value are read as 20xx, the rest as 19xx. */
    static final int CENTURY_CUTOFF = 30;

    private MrzDates() {
    }

    public static LocalDate parse(String yymmdd) {
        if (yymmdd == null || !yymmdd.matches("\\d{6}")) {
            throw new MrzFormatException("Invalid MRZ date: " + yymmdd);
        }
        int yy = Integer.parseInt(yymmdd.substring(0, 2));
        int month = Integer.parseInt(yymmdd.substring(2, 4));
        int day = Integer.parseInt(yymmdd.substring(4, 6));
        try {
            return LocalDate.of(toFullYear(yy), month, day);
        } catch (DateTimeException e) {
            throw new MrzFormatException("Invalid MRZ date: " + yymmdd);
        }
    }

    static int toFullYear(int yy) {
        return yy <= CENTURY_CUTOFF ? 2000 + yy : 1900 + yy;
    }
}
