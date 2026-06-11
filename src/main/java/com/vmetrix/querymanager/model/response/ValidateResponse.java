package com.vmetrix.querymanager.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response returned by POST /api/query/validate.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidateResponse {

    private boolean valid;

    /** List of validation error messages; empty when valid = true */
    private List<String> errors;
}

