package com.reconciliation.support;

import com.reconciliation.api.dto.QualifiedTableName;

import java.util.List;
import java.util.regex.Pattern;

public final class SqlIdentifiers {

    private static final Pattern PART = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*$");

    private SqlIdentifiers() {
    }

    public static QualifiedTableName parseTable(String qualifiedName) {
        if (qualifiedName == null || qualifiedName.isBlank()) {
            throw new IllegalArgumentException("Table name is required");
        }
        String trimmed = qualifiedName.trim();
        int dot = trimmed.indexOf('.');
        if (dot < 0) {
            validatePart(trimmed, "table");
            return new QualifiedTableName("dbo", trimmed);
        }
        String schema = trimmed.substring(0, dot).trim();
        String table = trimmed.substring(dot + 1).trim();
        if (schema.isEmpty() || table.isEmpty() || table.contains(".")) {
            throw new IllegalArgumentException(
                    "Table must be 'name' or 'schema.name' (single schema segment)");
        }
        validatePart(schema, "schema");
        validatePart(table, "table");
        return new QualifiedTableName(schema, table);
    }

    public static void validateColumn(String column) {
        validatePart(column, "column");
    }

    public static void validateParts(List<String> columns, String label) {
        for (String c : columns) {
            validatePart(c, label);
        }
    }

    private static void validatePart(String part, String role) {
        if (part == null || part.isBlank() || !PART.matcher(part).matches()) {
            throw new IllegalArgumentException("Invalid SQL identifier for " + role + ": " + part);
        }
    }

    public static String bracket(String identifier) {
        validatePart(identifier, "identifier");
        return "[" + identifier.replace("]", "]]") + "]";
    }
}
