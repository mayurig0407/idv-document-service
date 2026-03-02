package com.example.idv.mrz;

import java.time.LocalDate;

/**
 * Fields read from a TD3 (passport) machine-readable zone.
 */
public record MrzData(
        String documentType,
        String issuingState,
        String surname,
        String givenNames,
        String documentNumber,
        String nationality,
        LocalDate dateOfBirth,
        char sex,
        LocalDate expiryDate,
        String optionalData) {
}
