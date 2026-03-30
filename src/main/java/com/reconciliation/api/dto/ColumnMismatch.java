package com.reconciliation.api.dto;

public record ColumnMismatch(String columnName, Object sourceValue, Object targetValue) {
}
