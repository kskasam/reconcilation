package com.reconciliation.api.dto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record RowDifference(
        DifferenceType type,
        Map<String, Object> keyValues,
        List<ColumnMismatch> columnMismatches
) {
    public enum DifferenceType {
        MISSING_IN_TARGET,
        MISSING_IN_SOURCE,
        VALUE_MISMATCH
    }

    public static RowDifference missingInTarget(Map<String, Object> keyValues) {
        return new RowDifference(DifferenceType.MISSING_IN_TARGET, Map.copyOf(keyValues), List.of());
    }

    public static RowDifference missingInSource(Map<String, Object> keyValues) {
        return new RowDifference(DifferenceType.MISSING_IN_SOURCE, Map.copyOf(keyValues), List.of());
    }

    public static RowDifference valueMismatch(
            Map<String, Object> keyValues,
            List<ColumnMismatch> mismatches
    ) {
        return new RowDifference(DifferenceType.VALUE_MISMATCH, Map.copyOf(keyValues), List.copyOf(mismatches));
    }

    public static Map<String, Object> keySlice(Map<String, Object> row, List<String> keyColumns) {
        Map<String, Object> out = new LinkedHashMap<>();
        for (String k : keyColumns) {
            out.put(k, row.get(k));
        }
        return out;
    }
}
