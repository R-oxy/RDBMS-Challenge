package com.aronmangati.simpldb.parser;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.StringValue;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.ExpressionList;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.create.table.ColumnDefinition;
import net.sf.jsqlparser.statement.create.table.CreateTable;
import net.sf.jsqlparser.statement.delete.Delete;
import net.sf.jsqlparser.statement.insert.Insert;
import net.sf.jsqlparser.statement.select.*;
import net.sf.jsqlparser.statement.update.Update;
import net.sf.jsqlparser.statement.update.UpdateSet;

import java.util.*;

/**
 * SQL Parser using JSQLParser 4.9.
 * Credits to JSQLParser for the parsing logic.
 */
public class SqlParser {

    public ParsedStatement parse(String sql) throws JSQLParserException {
        Statement statement = CCJSqlParserUtil.parse(sql);

        if (statement instanceof CreateTable createTable) {
            return parseCreateTable(createTable);
        } else if (statement instanceof Insert insert) {
            return parseInsert(insert);
        } else if (statement instanceof Select select) {
            return parseSelect(select);
        } else if (statement instanceof Update update) {
            return parseUpdate(update);
        } else if (statement instanceof Delete delete) {
            return parseDelete(delete);
        }

        throw new UnsupportedOperationException("Unsupported SQL statement type");
    }

    private ParsedStatement parseCreateTable(CreateTable createTable) {
        String tableName = createTable.getTable().getName();
        List<String> columns = new ArrayList<>();
        Map<String, Object> metadata = new HashMap<>(); // Store types and constraints

        for (ColumnDefinition def : createTable.getColumnDefinitions()) {
            String colName = def.getColumnName();
            String colType = def.getColDataType().getDataType();
            columns.add(colName);
            metadata.put(colName, colType);
            
            if (def.getColumnSpecs() != null) {
                for (String spec : def.getColumnSpecs()) {
                    if (spec.equalsIgnoreCase("PRIMARY") || spec.equalsIgnoreCase("KEY")) {
                        metadata.put("PK", colName);
                    }
                    if (spec.equalsIgnoreCase("UNIQUE")) {
                        metadata.put("UNIQUE_" + colName, true);
                    }
                }
            }
        }
        
        return new ParsedStatement.Builder()
                .type(ParsedStatement.Type.CREATE_TABLE)
                .tableName(tableName)
                .columns(columns)
                .values(metadata)
                .build();
    }

    private ParsedStatement parseInsert(Insert insert) {
        String tableName = insert.getTable().getName();
        Map<String, Object> values = new HashMap<>();

        List<Column> columns = insert.getColumns();
        ExpressionList<?> expressionList = (ExpressionList<?>) insert.getValues().getExpressions();

        for (int i = 0; i < columns.size(); i++) {
            values.put(columns.get(i).getColumnName(), parseExpression(expressionList.get(i)));
        }

        return new ParsedStatement.Builder()
                .type(ParsedStatement.Type.INSERT)
                .tableName(tableName)
                .values(values)
                .build();
    }

    private ParsedStatement parseSelect(Select select) {
        PlainSelect plainSelect = select.getPlainSelect();
        String tableName = plainSelect.getFromItem().toString();
        
        List<String> selectCols = new ArrayList<>();
        for (SelectItem<?> item : plainSelect.getSelectItems()) {
            selectCols.add(item.toString());
        }

        ParsedStatement.Builder builder = new ParsedStatement.Builder()
                .tableName(tableName)
                .columns(selectCols);

        if (plainSelect.getJoins() != null && !plainSelect.getJoins().isEmpty()) {
            Join join = plainSelect.getJoins().get(0);
            builder.type(ParsedStatement.Type.JOIN);
            builder.otherTableName(join.getFromItem().toString());
            
            if (join.getOnExpressions() != null && !join.getOnExpressions().isEmpty()) {
                EqualsTo eq = (EqualsTo) join.getOnExpressions().iterator().next();
                builder.joinOnLeft(((Column) eq.getLeftExpression()).getColumnName());
                builder.joinOnRight(((Column) eq.getRightExpression()).getColumnName());
            }
        } else {
            builder.type(ParsedStatement.Type.SELECT);
        }

        if (plainSelect.getWhere() instanceof EqualsTo eq) {
            builder.whereCol(((Column) eq.getLeftExpression()).getColumnName());
            builder.whereVal(parseExpression(eq.getRightExpression()));
        }

        return builder.build();
    }

    private ParsedStatement parseUpdate(Update update) {
        String tableName = update.getTable().getName();
        UpdateSet updateSet = update.getUpdateSets().get(0);
        String colName = updateSet.getColumns().get(0).getColumnName();
        Object val = parseExpression(updateSet.getValues().get(0));

        ParsedStatement.Builder builder = new ParsedStatement.Builder()
                .type(ParsedStatement.Type.UPDATE)
                .tableName(tableName)
                .columns(List.of(colName))
                .values(Map.of(colName, val));

        if (update.getWhere() instanceof EqualsTo eq) {
            builder.whereCol(((Column) eq.getLeftExpression()).getColumnName());
            builder.whereVal(parseExpression(eq.getRightExpression()));
        }

        return builder.build();
    }

    private ParsedStatement parseDelete(Delete delete) {
        String tableName = delete.getTable().getName();
        ParsedStatement.Builder builder = new ParsedStatement.Builder()
                .type(ParsedStatement.Type.DELETE)
                .tableName(tableName);

        if (delete.getWhere() instanceof EqualsTo eq) {
            builder.whereCol(((Column) eq.getLeftExpression()).getColumnName());
            builder.whereVal(parseExpression(eq.getRightExpression()));
        }

        return builder.build();
    }

    private Object parseExpression(Expression expr) {
        if (expr instanceof LongValue lv) {
            return (int) lv.getValue();
        } else if (expr instanceof StringValue sv) {
            return sv.getValue();
        }
        return expr.toString();
    }
}
