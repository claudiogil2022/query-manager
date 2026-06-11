package com.vmetrix.querymanager.exception;

import java.util.Arrays;
import java.util.List;

/**
 * Thrown when a QueryRequest fails validation
 * (unknown entity/field, invalid comparator, malformed value, etc.)
 */
public class QueryValidationException extends RuntimeException {

    private final List<String> details;

    public QueryValidationException(String message) {
        super(message);
        this.details = Arrays.asList(message);
    }

    public QueryValidationException(String message, List<String> details) {
        super(message);
        this.details = details;
    }

    public List<String> getDetails() {
        return details;
    }
}

