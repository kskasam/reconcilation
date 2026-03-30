package com.reconciliation.api.dto;

import com.reconciliation.support.SqlIdentifiers;

public record QualifiedTableName(String schema, String table) {

    public static QualifiedTableName parse(String qualifiedName) {
        return SqlIdentifiers.parseTable(qualifiedName);
    }

    public String bracketed() {
        return SqlIdentifiers.bracket(schema) + "." + SqlIdentifiers.bracket(table);
    }
}
