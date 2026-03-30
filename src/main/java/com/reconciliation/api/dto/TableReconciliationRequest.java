package com.reconciliation.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record TableReconciliationRequest(
        @NotBlank String sourceTable,
        @NotBlank String targetTable,
        @NotEmpty List<@NotBlank String> keyColumns,
        List<@NotBlank String> compareColumns
) {
    public TableReconciliationRequest {
        compareColumns = compareColumns == null ? List.of() : compareColumns;
    }
}
