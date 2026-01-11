package com.aronmangati.simpldb.parser;

import net.sf.jsqlparser.JSQLParserException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SqlParserTest {
    private final SqlParser parser = new SqlParser();

    @Test
    public void testParseCreateTable() throws JSQLParserException {
        String sql = "CREATE TABLE users (id INT PRIMARY KEY, name STRING UNIQUE)";
        ParsedStatement stmt = parser.parse(sql);
        assertEquals(ParsedStatement.Type.CREATE_TABLE, stmt.getType());
        assertEquals("users", stmt.getTableName());
        assertEquals(2, stmt.getColumns().size());
        assertEquals("id", stmt.getValues().get("PK"));
        assertTrue((Boolean) stmt.getValues().get("UNIQUE_name"));
    }

    @Test
    public void testParseInsert() throws JSQLParserException {
        String sql = "INSERT INTO users (id, name) VALUES (1, 'Alice')";
        ParsedStatement stmt = parser.parse(sql);
        assertEquals(ParsedStatement.Type.INSERT, stmt.getType());
        assertEquals(1, stmt.getValues().get("id"));
        assertEquals("Alice", stmt.getValues().get("name"));
    }

    @Test
    public void testParseSelectWithWhere() throws JSQLParserException {
        String sql = "SELECT * FROM users WHERE id = 1";
        ParsedStatement stmt = parser.parse(sql);
        assertEquals(ParsedStatement.Type.SELECT, stmt.getType());
        assertEquals("id", stmt.getWhereCol());
        assertEquals(1, stmt.getWhereVal());
    }

    @Test
    public void testParseJoin() throws JSQLParserException {
        String sql = "SELECT * FROM users JOIN orders ON users.id = orders.user_id";
        ParsedStatement stmt = parser.parse(sql);
        assertEquals(ParsedStatement.Type.JOIN, stmt.getType());
        assertEquals("users", stmt.getTableName());
        assertEquals("orders", stmt.getOtherTableName());
        assertEquals("id", stmt.getJoinOnLeft());
        assertEquals("user_id", stmt.getJoinOnRight());
    }
}
