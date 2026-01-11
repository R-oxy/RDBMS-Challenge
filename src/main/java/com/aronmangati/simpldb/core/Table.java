package com.aronmangati.simpldb.core;

import java.util.*;

public class Table {
    private final String name;
    private final List<Column> columns;
    private final List<Row> rows = new ArrayList<>();
    private final String primaryKey;
    private final Set<String> uniqueKeys;
    private final Map<String, Index> indexes = new HashMap<>();

    public Table(String name, List<Column> columns, String primaryKey, Set<String> uniqueKeys) {
        this.name = name;
        this.columns = columns;
        this.primaryKey = primaryKey;
        this.uniqueKeys = uniqueKeys != null ? uniqueKeys : new HashSet<>();
        
        // Auto-create indexes for PK and unique keys
        if (primaryKey != null) {
            indexes.put(primaryKey, new Index());
        }
        for (String uk : this.uniqueKeys) {
            indexes.put(uk, new Index());
        }
    }

    public String getName() {
        return name;
    }

    public List<Column> getColumns() {
        return columns;
    }

    public void insert(Row row) {
        validateRow(row);
        checkConstraints(row, -1);
        
        int rowIndex = rows.size();
        rows.add(row);
        updateIndexes(row, rowIndex, true);
    }

    private void validateRow(Row row) {
        for (Column col : columns) {
            Object val = row.getValue(col);
            if (val != null) {
                if (col.getType() == Column.Type.INT && !(val instanceof Integer)) {
                    throw new IllegalArgumentException("Type mismatch for column " + col.getName() + ": expected INT");
                }
                if (col.getType() == Column.Type.STRING && !(val instanceof String)) {
                    throw new IllegalArgumentException("Type mismatch for column " + col.getName() + ": expected STRING");
                }
            }
        }
    }

    private void checkConstraints(Row row, int excludeIndex) {
        if (primaryKey != null) {
            checkUniqueConstraint(primaryKey, row, excludeIndex);
        }
        for (String uk : uniqueKeys) {
            checkUniqueConstraint(uk, row, excludeIndex);
        }
    }

    private void checkUniqueConstraint(String colName, Row row, int excludeIndex) {
        Column col = getColumnByName(colName);
        Object val = row.getValue(col);
        if (val == null) return;

        Index index = indexes.get(colName);
        List<Integer> existingIndices = index.get(val);
        for (Integer idx : existingIndices) {
            if (idx != excludeIndex) {
                throw new IllegalArgumentException("Unique constraint violation on column " + colName + " with value " + val);
            }
        }
    }

    private void updateIndexes(Row row, int rowIndex, boolean add) {
        for (Map.Entry<String, Index> entry : indexes.entrySet()) {
            Column col = getColumnByName(entry.getKey());
            Object val = row.getValue(col);
            if (val != null) {
                if (add) {
                    entry.getValue().add(val, rowIndex);
                } else {
                    entry.getValue().remove(val, rowIndex);
                }
            }
        }
    }

    private Column getColumnByName(String name) {
        return columns.stream()
                .filter(c -> c.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Column not found: " + name));
    }

    public List<Row> select(List<String> selectCols, String whereCol, Object whereVal) {
        List<Integer> targetIndices;
        if (whereCol != null && indexes.containsKey(whereCol)) {
            targetIndices = indexes.get(whereCol).get(whereVal);
        } else if (whereCol != null) {
            targetIndices = new ArrayList<>();
            Column col = getColumnByName(whereCol);
            for (int i = 0; i < rows.size(); i++) {
                if (Objects.equals(rows.get(i).getValue(col), whereVal)) {
                    targetIndices.add(i);
                }
            }
        } else {
            targetIndices = new ArrayList<>();
            for (int i = 0; i < rows.size(); i++) {
                targetIndices.add(i);
            }
        }

        List<Row> result = new ArrayList<>();
        for (Integer idx : targetIndices) {
            Row fullRow = rows.get(idx);
            if (selectCols == null || selectCols.contains("*")) {
                result.add(fullRow);
            } else {
                Map<Column, Object> projectedData = new HashMap<>();
                for (String colName : selectCols) {
                    Column col = getColumnByName(colName);
                    projectedData.put(col, fullRow.getValue(col));
                }
                result.add(new Row(projectedData));
            }
        }
        return result;
    }

    public int update(String setColName, Object setVal, String whereCol, Object whereVal) {
        Column setCol = getColumnByName(setColName);
        List<Row> toUpdate = select(null, whereCol, whereVal);
        int count = 0;

        for (Row oldRow : toUpdate) {
            int rowIndex = rows.indexOf(oldRow);
            Map<Column, Object> newData = new HashMap<>(oldRow.getData());
            newData.put(setCol, setVal);
            Row newRow = new Row(newData);
            
            validateRow(newRow);
            checkConstraints(newRow, rowIndex);
            
            updateIndexes(oldRow, rowIndex, false);
            rows.set(rowIndex, newRow);
            updateIndexes(newRow, rowIndex, true);
            count++;
        }
        return count;
    }

    public int delete(String whereCol, Object whereVal) {
        List<Row> toDelete = select(null, whereCol, whereVal);
        int count = toDelete.size();
        
        rows.removeAll(toDelete);
        rebuildIndexes();
        return count;
    }

    private void rebuildIndexes() {
        for (Index index : indexes.values()) {
            index.clear();
        }
        for (int i = 0; i < rows.size(); i++) {
            updateIndexes(rows.get(i), i, true);
        }
    }

    public List<Row> join(Table other, String onLeft, String onRight) {
        Column leftCol = this.getColumnByName(onLeft);
        Column rightCol = other.getColumnByName(onRight);
        List<Row> result = new ArrayList<>();

        List<Column> combinedCols = new ArrayList<>(this.columns);
        for (Column c : other.columns) {
            combinedCols.add(new Column(other.name + "_" + c.getName(), c.getType()));
        }

        for (Row leftRow : this.rows) {
            for (Row rightRow : other.rows) {
                if (Objects.equals(leftRow.getValue(leftCol), rightRow.getValue(rightCol))) {
                    Map<Column, Object> combinedData = new HashMap<>();
                    for (Column c : this.columns) {
                        combinedData.put(c, leftRow.getValue(c));
                    }
                    for (int i = 0; i < other.columns.size(); i++) {
                        combinedData.put(combinedCols.get(this.columns.size() + i), rightRow.getValue(other.columns.get(i)));
                    }
                    result.add(new Row(combinedData));
                }
            }
        }
        return result;
    }

    public List<Row> getAllRows() {
        return new ArrayList<>(rows);
    }
}
