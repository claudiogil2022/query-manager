package com.vmetrix.querymanager.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pagination {

    /** 0-based page number */
    private int page;

    /** Number of rows per page */
    private int size;
}

