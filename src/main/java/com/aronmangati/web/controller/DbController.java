package com.aronmangati.web.controller;

import com.aronmangati.simpldb.core.Database;
import com.aronmangati.simpldb.core.Row;
import com.aronmangati.simpldb.core.Column;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@Tag(name = "Database Operations", description = "Endpoints for executing SQL queries and managing the in-memory database")
@CrossOrigin(origins = "*") // Allow React app to connect
public class DbController {
    private final Database db = new Database();

    @PostConstruct
    public void init() throws Exception {
        db.execute("CREATE TABLE users (id INT PRIMARY KEY, name STRING UNIQUE, age INT)");
        db.execute("INSERT INTO users (id, name, age) VALUES (1, 'Alice', 30)");
        db.execute("INSERT INTO users (id, name, age) VALUES (2, 'Bob', 25)");
    }

    @GetMapping("/")
    @Operation(summary = "Home Page", description = "Returns the home page view.")
    public String index() {
        return "index";
    }

    @GetMapping("/users")
    @Operation(summary = "List Users", description = "Returns the view containing the list of all users.")
    public String listUsers(Model model) {
        List<Row> rows = db.selectAll("users");
        List<Map<String, Object>> userList = rows.stream().map(row -> {
            Map<String, Object> map = new HashMap<>();
            for (Map.Entry<Column, Object> entry : row.getData().entrySet()) {
                map.put(entry.getKey().getName(), entry.getValue());
            }
            return map;
        }).collect(Collectors.toList());
        model.addAttribute("users", userList);
        return "users-list";
    }

    @GetMapping("/users/add")
    @Operation(summary = "Add User Form", description = "Returns the view for adding a new user.")
    public String addForm() {
        return "users-add";
    }

    @PostMapping("/users/add")
    @Operation(summary = "Add User", description = "Creates a new user in the database.")
    public String addUser(@RequestParam int id, @RequestParam String name, @RequestParam int age) throws Exception {
        db.execute(String.format("INSERT INTO users (id, name, age) VALUES (%d, '%s', %d)", id, name, age));
        return "redirect:/users";
    }

    @GetMapping("/users/update/{id}")
    @Operation(summary = "Update User Form", description = "Returns the view for updating an existing user.")
    public String updateForm(@PathVariable int id, Model model) {
        List<Row> rows = db.selectAll("users");
        Row userRow = rows.stream()
                .filter(r -> r.getData().entrySet().stream()
                        .anyMatch(e -> e.getKey().getName().equalsIgnoreCase("id") && e.getValue().equals(id)))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        Map<String, Object> userMap = new HashMap<>();
        for (Map.Entry<Column, Object> entry : userRow.getData().entrySet()) {
            userMap.put(entry.getKey().getName(), entry.getValue());
        }
        model.addAttribute("user", userMap);
        return "users-update";
    }

    @PostMapping("/users/update")
    @Operation(summary = "Update User", description = "Updates an existing user in the database.")
    public String updateUser(@RequestParam int id, @RequestParam String name, @RequestParam int age) throws Exception {
        db.execute(String.format("UPDATE users SET name = '%s' WHERE id = %d", name, id));
        db.execute(String.format("UPDATE users SET age = %d WHERE id = %d", age, id));
        return "redirect:/users";
    }

    @GetMapping("/users/delete/{id}")
    @Operation(summary = "Delete User Confirmation", description = "Returns the confirmation view for deleting a user.")
    public String deleteConfirm(@PathVariable int id, Model model) {
        model.addAttribute("id", id);
        return "users-delete";
    }

    @PostMapping("/users/delete")
    @Operation(summary = "Delete User", description = "Deletes a user from the database.")
    public String deleteUser(@RequestParam int id) throws Exception {
        db.execute(String.format("DELETE FROM users WHERE id = %d", id));
        return "redirect:/users";
    }

    @PostMapping("/execute")
    @ResponseBody
    @Operation(summary = "Execute SQL Query", description = "Executes a raw SQL query against the in-memory database and returns the result.")
    public Map<String, Object> executeSql(@RequestBody String sql) {
        Map<String, Object> response = new HashMap<>();
        try {
            Object result = db.execute(sql);
            response.put("success", true);
            if (result instanceof List<?> rows) {
                response.put("data", rows.stream().map(r -> {
                    Map<String, Object> map = new HashMap<>();
                    ((Row)r).getData().forEach((k,v) -> map.put(k.getName(), v));
                    return map;
                }).collect(Collectors.toList()));
            } else {
                response.put("message", result.toString());
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }
        return response;
    }
}
