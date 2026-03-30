package com.reconciliation.repository;

import com.reconciliation.api.dto.QualifiedTableName;
import com.reconciliation.support.SqlIdentifiers;
import org.springframework.jdbc.core.ColumnMapRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class TableDataRepository {

    private static final ColumnMapRowMapper ROW_MAPPER = new ColumnMapRowMapper();

    private final JdbcTemplate jdbcTemplate;

    public TableDataRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<String> findColumnNames(QualifiedTableName table) {
        String sql = """
                SELECT COLUMN_NAME
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?
                ORDER BY ORDINAL_POSITION
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString(1), table.schema(), table.table());
    }

    public List<Map<String, Object>> fetchRows(
            QualifiedTableName table,
            List<String> columnsInOrder
    ) {
        if (columnsInOrder.isEmpty()) {
            throw new IllegalArgumentException("No columns selected for " + table.bracketed());
        }
        for (String c : columnsInOrder) {
            SqlIdentifiers.validateColumn(c);
        }
        String selectList = columnsInOrder.stream()
                .map(SqlIdentifiers::bracket)
                .collect(Collectors.joining(", "));
        String sql = "SELECT " + selectList + " FROM " + table.bracketed();
        List<Map<String, Object>> raw = jdbcTemplate.query(sql, ROW_MAPPER);
        List<Map<String, Object>> normalized = new ArrayList<>(raw.size());
        for (Map<String, Object> row : raw) {
            Map<String, Object> canonical = new LinkedHashMap<>();
            for (String col : columnsInOrder) {
                Object value = row.get(col);
                if (value == null) {
                    for (Map.Entry<String, Object> e : row.entrySet()) {
                        if (e.getKey().equalsIgnoreCase(col)) {
                            value = e.getValue();
                            break;
                        }
                    }
                }
                canonical.put(col, value);
            }
            normalized.add(canonical);
        }
        return normalized;
    }

    public List<String> resolveCompareColumns(
            QualifiedTableName source,
            QualifiedTableName target,
            List<String> keyColumns,
            List<String> requestedCompareColumns
    ) {
        List<String> sourceCols = findColumnNames(source);
        List<String> targetCols = findColumnNames(target);
        Set<String> sourceSet = new LinkedHashSet<>(sourceCols);
        Set<String> targetSet = new LinkedHashSet<>(targetCols);

        for (String key : keyColumns) {
            if (!sourceSet.contains(key) || !targetSet.contains(key)) {
                throw new IllegalArgumentException(
                        "Key column '" + key + "' must exist in both tables");
            }
        }

        if (requestedCompareColumns != null && !requestedCompareColumns.isEmpty()) {
            List<String> out = new ArrayList<>();
            for (String c : requestedCompareColumns) {
                SqlIdentifiers.validateColumn(c);
                if (keyColumns.contains(c)) {
                    throw new IllegalArgumentException(
                            "Compare column '" + c + "' cannot be a key column");
                }
                if (!sourceSet.contains(c) || !targetSet.contains(c)) {
                    throw new IllegalArgumentException(
                            "Compare column '" + c + "' must exist in both tables");
                }
                out.add(c);
            }
            return out;
        }

        Set<String> keys = new LinkedHashSet<>(keyColumns);
        List<String> intersection = new ArrayList<>();
        for (String c : sourceCols) {
            if (keys.contains(c)) {
                continue;
            }
            if (targetSet.contains(c)) {
                intersection.add(c);
            }
        }
        return intersection;
    }
}
