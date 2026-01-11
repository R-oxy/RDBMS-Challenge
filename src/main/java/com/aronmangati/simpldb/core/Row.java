package com.aronmangati.simpldb.core;

import java.util.Map;
import java.util.stream.Collectors;

public class Row {
    private final Map<Column, Object> data;

    public Row(Map<Column, Object> data) {
        this.data = data;
    }

    public Object getValue(Column column) {
        return data.get(column);
    }

    public Map<Column, Object> getData() {
        return data;
    }

    @Override
    public String toString() {
        return data.entrySet().stream()
                .map(e -> e.getKey().getName() + "=" + e.getValue())
                .collect(Collectors.joining(", ", "{", "}"));
    }
}
