package com.example.idv.api;

import com.example.idv.mrz.CheckDigitField;
import com.example.idv.verification.Decision;
import com.example.idv.verification.RejectionReason;
import com.example.idv.verification.VerificationResult;
import java.util.List;

/**
 * Response body of POST /v1/documents/verify (contract v1, frozen: mobile clients depend on it).
 */
public record VerifyResponse(
        Decision decision,
        List<RejectionReason> reasons,
        List<CheckDigitField> failedChecks) {

    static VerifyResponse from(VerificationResult result) {
        return new VerifyResponse(result.decision(), result.reasons(), result.failedChecks());
    }
}
