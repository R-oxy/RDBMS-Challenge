package com.aronmangati.simpldb.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Index {
    private final Map<Object, List<Integer>> indexMap = new HashMap<>();

    public void add(Object value, int rowIndex) {
        indexMap.computeIfAbsent(value, k -> new ArrayList<>()).add(rowIndex);
    }

    public void remove(Object value, int rowIndex) {
        List<Integer> indices = indexMap.get(value);
        if (indices != null) {
            indices.remove(Integer.valueOf(rowIndex));
            if (indices.isEmpty()) {
                indexMap.remove(value);
            }
        }
    }

    public List<Integer> get(Object value) {
        return indexMap.getOrDefault(value, new ArrayList<>());
    }

    public void clear() {
        indexMap.clear();
    }
}
