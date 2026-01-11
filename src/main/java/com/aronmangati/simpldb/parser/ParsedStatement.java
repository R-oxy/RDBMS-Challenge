package com.aronmangati.simpldb.parser;

import java.util.List;
import java.util.Map;

public class ParsedStatement {
    public enum Type {
        CREATE_TABLE, INSERT, SELECT, UPDATE, DELETE, JOIN
    }

    private final Type type;
    private final String tableName;
    private final String otherTableName; // For JOIN
    private final List<String> columns;
    private final Map<String, Object> values;
    private final String whereCol;
    private final Object whereVal;
    private final String joinOnLeft;
    private final String joinOnRight;

    private ParsedStatement(Builder builder) {
        this.type = builder.type;
        this.tableName = builder.tableName;
        this.otherTableName = builder.otherTableName;
        this.columns = builder.columns;
        this.values = builder.values;
        this.whereCol = builder.whereCol;
        this.whereVal = builder.whereVal;
        this.joinOnLeft = builder.joinOnLeft;
        this.joinOnRight = builder.joinOnRight;
    }

    public Type getType() { return type; }
    public String getTableName() { return tableName; }
    public String getOtherTableName() { return otherTableName; }
    public List<String> getColumns() { return columns; }
    public Map<String, Object> getValues() { return values; }
    public String getWhereCol() { return whereCol; }
    public Object getWhereVal() { return whereVal; }
    public String getJoinOnLeft() { return joinOnLeft; }
    public String getJoinOnRight() { return joinOnRight; }

    public static class Builder {
        private Type type;
        private String tableName;
        private String otherTableName;
        private List<String> columns;
        private Map<String, Object> values;
        private String whereCol;
        private Object whereVal;
        private String joinOnLeft;
        private String joinOnRight;

        public Builder type(Type type) { this.type = type; return this; }
        public Builder tableName(String tableName) { this.tableName = tableName; return this; }
        public Builder otherTableName(String otherTableName) { this.otherTableName = otherTableName; return this; }
        public Builder columns(List<String> columns) { this.columns = columns; return this; }
        public Builder values(Map<String, Object> values) { this.values = values; return this; }
        public Builder whereCol(String whereCol) { this.whereCol = whereCol; return this; }
        public Builder whereVal(Object whereVal) { this.whereVal = whereVal; return this; }
        public Builder joinOnLeft(String joinOnLeft) { this.joinOnLeft = joinOnLeft; return this; }
        public Builder joinOnRight(String joinOnRight) { this.joinOnRight = joinOnRight; return this; }

        public ParsedStatement build() { return new ParsedStatement(this); }
    }
}
