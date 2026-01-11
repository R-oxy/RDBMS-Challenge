package com.aronmangati.simpldb.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class TableTest {
    private Table table;
    private Column idCol;
    private Column nameCol;

    @BeforeEach
    public void setup() {
        idCol = new Column("id", Column.Type.INT);
        nameCol = new Column("name", Column.Type.STRING);
        table = new Table("users", List.of(idCol, nameCol), "id", Set.of("name"));
    }

    @Test
    public void testInsertAndSelect() {
        Map<Column, Object> data = new HashMap<>();
        data.put(idCol, 1);
        data.put(nameCol, "Alice");
        table.insert(new Row(data));

        List<Row> results = table.select(null, "id", 1);
        assertEquals(1, results.size());
        assertEquals("Alice", results.get(0).getValue(nameCol));
    }

    @Test
    public void testUniqueConstraint() {
        Map<Column, Object> data1 = new HashMap<>();
        data1.put(idCol, 1);
        data1.put(nameCol, "Alice");
        table.insert(new Row(data1));

        Map<Column, Object> data2 = new HashMap<>();
        data2.put(idCol, 2);
        data2.put(nameCol, "Alice"); // Duplicate name

        assertThrows(IllegalArgumentException.class, () -> table.insert(new Row(data2)));
    }

    @Test
    public void testUpdate() {
        Map<Column, Object> data = new HashMap<>();
        data.put(idCol, 1);
        data.put(nameCol, "Alice");
        table.insert(new Row(data));

        table.update("name", "Bob", "id", 1);
        List<Row> results = table.select(null, "id", 1);
        assertEquals("Bob", results.get(0).getValue(nameCol));
    }

    @Test
    public void testDelete() {
        Map<Column, Object> data = new HashMap<>();
        data.put(idCol, 1);
        data.put(nameCol, "Alice");
        table.insert(new Row(data));

        table.delete("id", 1);
        List<Row> results = table.select(null, "id", 1);
        assertEquals(0, results.size());
    }

    @Test
    public void testJoin() {
        Table orders = new Table("orders", List.of(
                new Column("order_id", Column.Type.INT),
                new Column("user_id", Column.Type.INT)
        ), "order_id", null);

        Map<Column, Object> userData = new HashMap<>();
        userData.put(idCol, 1);
        userData.put(nameCol, "Alice");
        table.insert(new Row(userData));

        Map<Column, Object> orderData = new HashMap<>();
        orderData.put(orders.getColumns().get(0), 101);
        orderData.put(orders.getColumns().get(1), 1);
        orders.insert(new Row(orderData));

        List<Row> joined = table.join(orders, "id", "user_id");
        assertEquals(1, joined.size());
    }
}
