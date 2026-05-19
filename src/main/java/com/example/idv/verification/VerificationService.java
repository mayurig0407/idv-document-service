package com.example.idv.verification;

import com.example.idv.mrz.CheckDigitField;
import com.example.idv.mrz.CheckDigits;
import com.example.idv.mrz.MrzData;
import com.example.idv.mrz.MrzParser;
import com.example.idv.policy.EligibilityPolicy;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class VerificationService {

    private static final Logger log = LoggerFactory.getLogger(VerificationService.class);

    private final MrzParser parser;
    private final EligibilityPolicy policy;

    public VerificationService(MrzParser parser, EligibilityPolicy policy) {
        this.parser = parser;
        this.policy = policy;
    }

    public VerificationResult verify(String line1, String line2) {
        MrzData mrz = parser.parse(line1, line2);
        List<CheckDigitField> failedChecks = CheckDigits.failedChecks(line2);
        VerificationResult result = failedChecks.isEmpty()
                ? policy.evaluate(mrz)
                : VerificationResult.checkDigitMismatch(failedChecks);
        log.info("Document {} verified: {} {}", mask(mrz.documentNumber()), result.decision(), result.reasons());
        return result;
    }

    /** Keeps personal data out of the logs: only the last 3 characters of the document number are shown. */
    static String mask(String documentNumber) {
        int visible = Math.min(3, documentNumber.length());
        int hidden = documentNumber.length() - visible;
        return "*".repeat(hidden) + documentNumber.substring(hidden);
    }
}
