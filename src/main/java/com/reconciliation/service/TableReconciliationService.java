package com.reconciliation.service;

import com.reconciliation.api.dto.ColumnMismatch;
import com.reconciliation.api.dto.QualifiedTableName;
import com.reconciliation.api.dto.RowDifference;
import com.reconciliation.api.dto.TableReconciliationRequest;
import com.reconciliation.api.dto.TableReconciliationResult;
import com.reconciliation.repository.TableDataRepository;
import com.reconciliation.support.SqlIdentifiers;
import com.reconciliation.support.ValueComparer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class TableReconciliationService {

    private final TableDataRepository tableDataRepository;

    public TableReconciliationService(TableDataRepository tableDataRepository) {
        this.tableDataRepository = tableDataRepository;
    }

    public TableReconciliationResult reconcile(TableReconciliationRequest request) {
        SqlIdentifiers.validateParts(request.keyColumns(), "key column");

        QualifiedTableName source = QualifiedTableName.parse(request.sourceTable());
        QualifiedTableName target = QualifiedTableName.parse(request.targetTable());

        List<String> compareColumns = tableDataRepository.resolveCompareColumns(
                source,
                target,
                request.keyColumns(),
                request.compareColumns()
        );

        List<String> selectColumns = mergeUnique(request.keyColumns(), compareColumns);

        List<Map<String, Object>> sourceRows = tableDataRepository.fetchRows(source, selectColumns);
        List<Map<String, Object>> targetRows = tableDataRepository.fetchRows(target, selectColumns);

        Comparator<Map<String, Object>> keyComparator = keyComparator(request.keyColumns());
        sourceRows.sort(keyComparator);
        targetRows.sort(keyComparator);

        List<RowDifference> differences = new ArrayList<>();
        long matchedKeys = 0;
        long rowsWithValueDifferences = 0;

        int i = 0;
        int j = 0;
        while (i < sourceRows.size() || j < targetRows.size()) {
            if (i >= sourceRows.size()) {
                differences.add(RowDifference.missingInSource(
                        RowDifference.keySlice(targetRows.get(j), request.keyColumns())));
                j++;
                continue;
            }
            if (j >= targetRows.size()) {
                differences.add(RowDifference.missingInTarget(
                        RowDifference.keySlice(sourceRows.get(i), request.keyColumns())));
                i++;
                continue;
            }

            Map<String, Object> sRow = sourceRows.get(i);
            Map<String, Object> tRow = targetRows.get(j);
            int keyCmp = keyComparator.compare(sRow, tRow);

            if (keyCmp < 0) {
                differences.add(RowDifference.missingInTarget(
                        RowDifference.keySlice(sRow, request.keyColumns())));
                i++;
            } else if (keyCmp > 0) {
                differences.add(RowDifference.missingInSource(
                        RowDifference.keySlice(tRow, request.keyColumns())));
                j++;
            } else {
                matchedKeys++;
                List<ColumnMismatch> mismatches = findMismatches(sRow, tRow, compareColumns);
                if (!mismatches.isEmpty()) {
                    rowsWithValueDifferences++;
                    differences.add(RowDifference.valueMismatch(
                            RowDifference.keySlice(sRow, request.keyColumns()),
                            mismatches));
                }
                i++;
                j++;
            }
        }

        return new TableReconciliationResult(
                sourceRows.size(),
                targetRows.size(),
                matchedKeys,
                rowsWithValueDifferences,
                differences
        );
    }

    private List<String> mergeUnique(List<String> keys, List<String> compareColumns) {
        LinkedHashSet<String> ordered = new LinkedHashSet<>();
        ordered.addAll(keys);
        ordered.addAll(compareColumns);
        return List.copyOf(ordered);
    }

    private Comparator<Map<String, Object>> keyComparator(List<String> keyColumns) {
        return (a, b) -> {
            for (String col : keyColumns) {
                int c = ValueComparer.compareKeyParts(
                        Objects.requireNonNull(a).get(col),
                        Objects.requireNonNull(b).get(col));
                if (c != 0) {
                    return c;
                }
            }
            return 0;
        };
    }

    private List<ColumnMismatch> findMismatches(
            Map<String, Object> sourceRow,
            Map<String, Object> targetRow,
            List<String> compareColumns
    ) {
        List<ColumnMismatch> mismatches = new ArrayList<>();
        for (String col : compareColumns) {
            Object s = sourceRow.get(col);
            Object t = targetRow.get(col);
            if (!ValueComparer.areEqual(s, t)) {
                mismatches.add(new ColumnMismatch(col, s, t));
            }
        }
        return mismatches;
    }
}
