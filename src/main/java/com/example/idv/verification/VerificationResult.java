package com.example.idv.verification;

import com.example.idv.mrz.CheckDigitField;
import java.util.List;

public record VerificationResult(
        Decision decision,
        List<RejectionReason> reasons,
        List<CheckDigitField> failedChecks) {

    public VerificationResult {
        reasons = List.copyOf(reasons);
        failedChecks = List.copyOf(failedChecks);
    }

    public static VerificationResult accepted() {
        return new VerificationResult(Decision.ACCEPTED, List.of(), List.of());
    }

    public static VerificationResult rejected(List<RejectionReason> reasons) {
        return new VerificationResult(Decision.REJECTED, reasons, List.of());
    }

    public static VerificationResult checkDigitMismatch(List<CheckDigitField> failedChecks) {
        return new VerificationResult(
                Decision.REJECTED, List.of(RejectionReason.CHECK_DIGIT_MISMATCH), failedChecks);
    }
}
