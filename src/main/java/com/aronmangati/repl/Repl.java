package com.aronmangati.repl;

import com.aronmangati.simpldb.core.Database;
import com.aronmangati.simpldb.core.Row;
import com.aronmangati.simpldb.core.Column;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Repl {
    public static void main(String[] args) {
        Database db = new Database();
        Scanner scanner = new Scanner(System.in);
        System.out.println("Pesapal RDBMS REPL");
        System.out.println("Type SQL queries or 'exit' to quit.");

        while (true) {
            System.out.print("db> ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("exit")) break;
            if (input.isEmpty()) continue;

            try {
                Object result = db.execute(input);
                if (result instanceof String msg) {
                    System.out.println(msg);
                } else if (result instanceof List<?> rows) {
                    printTable((List<Row>) rows);
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printTable(List<Row> rows) {
        if (rows.isEmpty()) {
            System.out.println("Empty result set.");
            return;
        }

        // Get all columns from the result set
        List<Column> columns = rows.get(0).getData().keySet().stream().toList();
        
        // Simple ASCII table
        String header = columns.stream().map(Column::getName).collect(Collectors.joining(" | "));
        System.out.println("-".repeat(header.length()));
        System.out.println(header);
        System.out.println("-".repeat(header.length()));
        
        for (Row row : rows) {
            String rowStr = columns.stream()
                    .map(col -> String.valueOf(row.getValue(col)))
                    .collect(Collectors.joining(" | "));
            System.out.println(rowStr);
        }
        System.out.println("-".repeat(header.length()));
        System.out.println(rows.size() + " row(s) in set.");
    }
}
