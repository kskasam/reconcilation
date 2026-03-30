package com.reconciliation.api.dto;

import java.util.List;

public record TableReconciliationResult(
        long sourceRowCount,
        long targetRowCount,
        long matchedKeys,
        long rowsWithValueDifferences,
        List<RowDifference> differences
) {
}
