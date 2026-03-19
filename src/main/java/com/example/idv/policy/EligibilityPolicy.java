package com.example.idv.policy;

import com.example.idv.mrz.MrzData;
import com.example.idv.verification.RejectionReason;
import com.example.idv.verification.VerificationResult;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Eligibility rules from docs/verification-rules.md: on the verification date (today, UTC)
 * the holder must be at least 18 and the document must not be expired.
 */
@Component
public class EligibilityPolicy {

    static final int MINIMUM_AGE = 18;

    public VerificationResult evaluate(MrzData mrz) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        List<RejectionReason> reasons = new ArrayList<>();

        if (Period.between(mrz.dateOfBirth(), today).getYears() < MINIMUM_AGE) {
            reasons.add(RejectionReason.UNDERAGE);
        }
        // A document is valid up to and including its expiry date.
        if (mrz.expiryDate().isBefore(today)) {
            reasons.add(RejectionReason.DOCUMENT_EXPIRED);
        }
        return reasons.isEmpty() ? VerificationResult.accepted() : VerificationResult.rejected(reasons);
    }
}
