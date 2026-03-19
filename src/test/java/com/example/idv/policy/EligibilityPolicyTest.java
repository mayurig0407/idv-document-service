package com.example.idv.policy;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.idv.mrz.MrzData;
import com.example.idv.verification.Decision;
import com.example.idv.verification.RejectionReason;
import com.example.idv.verification.VerificationResult;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EligibilityPolicyTest {

    private final EligibilityPolicy policy = new EligibilityPolicy();

    @Test
    void acceptsAdultWithValidDocument() {
        VerificationResult result = policy.evaluate(mrz(LocalDate.of(1990, 4, 12), LocalDate.of(2029, 9, 18)));

        assertThat(result.decision()).isEqualTo(Decision.ACCEPTED);
        assertThat(result.reasons()).isEmpty();
    }

    @Test
    void rejectsExpiredDocument() {
        VerificationResult result = policy.evaluate(mrz(LocalDate.of(1990, 4, 12), LocalDate.of(2020, 1, 1)));

        assertThat(result.decision()).isEqualTo(Decision.REJECTED);
        assertThat(result.reasons()).containsExactly(RejectionReason.DOCUMENT_EXPIRED);
    }

    private static MrzData mrz(LocalDate dateOfBirth, LocalDate expiryDate) {
        return new MrzData("P", "UTO", "MARLOW", "ELENA ROSE", "YT8305LM2", "UTO",
                dateOfBirth, 'F', expiryDate, "");
    }
}
