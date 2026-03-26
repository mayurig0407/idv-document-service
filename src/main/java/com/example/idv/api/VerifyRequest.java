package com.example.idv.api;

import jakarta.validation.constraints.NotBlank;

/**
 * Request body of POST /v1/documents/verify (contract v1, frozen).
 */
public record VerifyRequest(@NotBlank String mrzLine1, @NotBlank String mrzLine2) {
}
