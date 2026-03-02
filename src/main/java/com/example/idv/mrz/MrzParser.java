package com.example.idv.mrz;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Parses the two 44-character lines of a TD3 passport MRZ (ICAO 9303 Part 4).
 * Check digits are validated separately by {@link CheckDigits}.
 */
@Component
public class MrzParser {

    static final int TD3_LINE_LENGTH = 44;

    private static final Pattern TD3_LINE = Pattern.compile("[A-Z0-9<]{" + TD3_LINE_LENGTH + "}");

    public MrzData parse(String line1, String line2) {
        requireTd3Line(line1, "line 1");
        requireTd3Line(line2, "line 2");
        if (line1.charAt(0) != 'P') {
            throw new MrzFormatException("Only TD3 passports (document type P) are supported");
        }

        String[] names = line1.substring(5).split("<<", 2);

        return new MrzData(
                withoutFiller(line1.substring(0, 2)),
                withoutFiller(line1.substring(2, 5)),
                toText(names[0]),
                names.length > 1 ? toText(names[1]) : "",
                withoutFiller(line2.substring(0, 9)),
                withoutFiller(line2.substring(10, 13)),
                parseBirthDate(line2.substring(13, 19)),
                line2.charAt(20),
                parseExpiryDate(line2.substring(21, 27)),
                withoutFiller(line2.substring(28, 42)));
    }

    /** A birth date cannot be in the future, so a date after today belongs to the previous century. */
    private static LocalDate parseBirthDate(String yymmdd) {
        LocalDate date = parseDate(yymmdd);
        return date.isAfter(LocalDate.now(ZoneOffset.UTC)) ? date.minusYears(100) : date;
    }

    /** Passports are valid for at most 10 years, so expiry dates are always in this century. */
    private static LocalDate parseExpiryDate(String yymmdd) {
        return parseDate(yymmdd);
    }

    private static LocalDate parseDate(String yymmdd) {
        if (!yymmdd.matches("\\d{6}")) {
            throw new MrzFormatException("Invalid MRZ date: " + yymmdd);
        }
        try {
            return LocalDate.of(
                    2000 + Integer.parseInt(yymmdd.substring(0, 2)),
                    Integer.parseInt(yymmdd.substring(2, 4)),
                    Integer.parseInt(yymmdd.substring(4, 6)));
        } catch (DateTimeException e) {
            throw new MrzFormatException("Invalid MRZ date: " + yymmdd);
        }
    }

    private static void requireTd3Line(String line, String name) {
        if (line == null || !TD3_LINE.matcher(line).matches()) {
            throw new MrzFormatException(
                    "MRZ " + name + " must be " + TD3_LINE_LENGTH + " characters of A-Z, 0-9 or '<'");
        }
    }

    private static String withoutFiller(String field) {
        return field.replace("<", "");
    }

    private static String toText(String field) {
        return field.replace('<', ' ').trim();
    }
}
