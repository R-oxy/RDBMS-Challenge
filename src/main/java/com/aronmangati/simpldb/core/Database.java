package com.aronmangati.simpldb.core;

import com.aronmangati.simpldb.parser.ParsedStatement;
import com.aronmangati.simpldb.parser.SqlParser;
import net.sf.jsqlparser.JSQLParserException;

import java.util.*;

public class Database {
    private final Map<String, Table> tables = new HashMap<>();
    private final SqlParser parser = new SqlParser();

    public Object execute(String sql) throws JSQLParserException {
        ParsedStatement stmt = parser.parse(sql);
        return execute(stmt);
    }

    public Object execute(ParsedStatement stmt) {
        return switch (stmt.getType()) {
            case CREATE_TABLE -> createTable(stmt);
            case INSERT -> insert(stmt);
            case SELECT -> select(stmt);
            case UPDATE -> update(stmt);
            case DELETE -> delete(stmt);
            case JOIN -> join(stmt);
        };
    }

    private String createTable(ParsedStatement stmt) {
        String tableName = stmt.getTableName();
        if (tables.containsKey(tableName)) {
            throw new IllegalArgumentException("Table already exists: " + tableName);
        }

        List<Column> columns = new ArrayList<>();
        Map<String, Object> metadata = stmt.getValues();
        String pk = (String) metadata.get("PK");
        Set<String> uniqueKeys = new HashSet<>();

        for (String colName : stmt.getColumns()) {
            String typeStr = (String) metadata.get(colName);
            Column.Type type = typeStr.equalsIgnoreCase("INT") ? Column.Type.INT : Column.Type.STRING;
            columns.add(new Column(colName, type));
            
            if (metadata.containsKey("UNIQUE_" + colName)) {
                uniqueKeys.add(colName);
            }
        }

        tables.put(tableName, new Table(tableName, columns, pk, uniqueKeys));
        return "Table " + tableName + " created successfully.";
    }

    private String insert(ParsedStatement stmt) {
        Table table = getTable(stmt.getTableName());
        Map<Column, Object> data = new HashMap<>();
        for (Map.Entry<String, Object> entry : stmt.getValues().entrySet()) {
            Column col = table.getColumns().stream()
                    .filter(c -> c.getName().equalsIgnoreCase(entry.getKey()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Column not found: " + entry.getKey()));
            data.put(col, entry.getValue());
        }
        table.insert(new Row(data));
        return "1 row inserted.";
    }

    private List<Row> select(ParsedStatement stmt) {
        Table table = getTable(stmt.getTableName());
        return table.select(stmt.getColumns(), stmt.getWhereCol(), stmt.getWhereVal());
    }

    private String update(ParsedStatement stmt) {
        Table table = getTable(stmt.getTableName());
        String setCol = stmt.getColumns().get(0);
        Object setVal = stmt.getValues().get(setCol);
        int count = table.update(setCol, setVal, stmt.getWhereCol(), stmt.getWhereVal());
        return count + " row(s) updated.";
    }

    private String delete(ParsedStatement stmt) {
        Table table = getTable(stmt.getTableName());
        int count = table.delete(stmt.getWhereCol(), stmt.getWhereVal());
        return count + " row(s) deleted.";
    }

    private List<Row> join(ParsedStatement stmt) {
        Table left = getTable(stmt.getTableName());
        Table right = getTable(stmt.getOtherTableName());
        return left.join(right, stmt.getJoinOnLeft(), stmt.getJoinOnRight());
    }

    private Table getTable(String name) {
        Table table = tables.get(name);
        if (table == null) {
            throw new IllegalArgumentException("Table not found: " + name);
        }
        return table;
    }

    public List<Row> selectAll(String tableName) {
        return getTable(tableName).getAllRows();
    }
    
    public Table getTableRaw(String name) {
        return tables.get(name);
    }
}
