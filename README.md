# Pesapal RDBMS Challenge

Simple in-memory relational database management system (RDBMS) implemented in Java. Supports basic SQL-like syntax for table creation, CRUD operations, indexing, and joins.

## Features
- **SQL-like Syntax**: Supports `CREATE TABLE`, `INSERT`, `SELECT`, `UPDATE`, `DELETE`, and `JOIN`.
- **In-Memory Storage**: Data is stored entirely in memory.
- **Indexing**: Basic hash-based indexing for Primary Keys and Unique keys.
- **REPL Mode**: Interactive command-line interface.
- **Web UI**: Trivial Spring Boot web application with Thymeleaf for CRUD operations.
- **REST API**: Endpoint for executing SQL queries programmatically.
- **CORS Enabled**: Backend is configured to accept requests from frontend applications (e.g., React).
- **API Documentation**: Integrated Swagger UI for exploring and testing API endpoints.

## React Frontend Integration
The backend is designed to work seamlessly with a React frontend. You can find the companion frontend application here:
[Sweet User Management Frontend](https://github.com/R-oxy/user-management-frontend)

### How to Access the Frontend
1.  **Start the Backend**: Ensure this Spring Boot application is running on `http://localhost:8080`.
2.  **Setup Frontend**:
    - Clone the repository: `git clone https://github.com/R-oxy/user-management-frontend`
    - Navigate to the directory: `cd user-management-frontend`
    - Install dependencies: `npm install`
    - Start the dev server: `npm run dev`
3.  **Access the UI**: Open your browser to the URL displayed in the terminal (typically `http://localhost:5173` or `http://localhost:8081`).

The frontend provides a modern UI using React, TypeScript, and Tailwind CSS to perform CRUD operations on the `users` table via the backend's `/execute` endpoint.

## Setup & Running

### For Non-Java Users (Installation)
If you haven't interacted with Java before, you need to install the following:
1.  **Java Development Kit (JDK) 17 or higher**:
    - Download from [Adoptium (Eclipse Temurin)](https://adoptium.net/temurin/releases/?version=17) or [Oracle](https://www.oracle.com/java/technologies/downloads/#java17).
    - Follow the installation instructions for your OS.
    - Verify by running `java -version` in your terminal.
2.  **Maven**:
    - Download from [Apache Maven](https://maven.apache.org/download.cgi).
    - Follow the [installation instructions](https://maven.apache.org/install.html).
    - Verify by running `mvn -version`.

### Build
```bash
mvn clean install
```

### Run REPL
```bash
java -jar target/pesapal-rdbms-challenge-0.0.1-SNAPSHOT.jar repl
```
Example queries:
- `CREATE TABLE users (id INT PRIMARY KEY, name STRING UNIQUE, age INT);`
- `INSERT INTO users (id, name, age) VALUES (1, 'Alice', 37);`
- `SELECT * FROM users WHERE id = 1;`

### Run Web App
```bash
mvn spring-boot:run
```
- **Web UI**: [http://localhost:8080/](http://localhost:8080/)
- **Swagger Documentation**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## Testing the API

### Swagger UI
The easiest way to test the API is through Swagger UI.
1. Start the application.
2. Open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html).
3. All endpoints (including UI and REST) are documented here.
4. Expand the `POST /execute` endpoint.
5. Click "Try it out", enter a SQL query in the request body (e.g., `SELECT * FROM users`), and click "Execute".

### cURL
You can also test the API using `curl` from your terminal.

**Select all users:**
```bash
curl -X POST http://localhost:8080/execute \
     -H "Content-Type: text/plain" \
     -d "SELECT * FROM users"
```

**Insert a new user:**
```bash
curl -X POST http://localhost:8080/execute \
     -H "Content-Type: text/plain" \
     -d "INSERT INTO users (id, name, age) VALUES (3, 'Charlie', 22)"
```

### Postman
1. Create a new request.
2. Set the method to `POST`.
3. Set the URL to `http://localhost:8080/execute`.
4. Go to the **Headers** tab and add `Content-Type: text/plain`.
5. Go to the **Body** tab, select **raw**, and enter your SQL query (e.g., `SELECT * FROM users`).
6. Click **Send**.

## Project Structure
- `com.aronmangati.simpldb.core`: Core RDBMS logic (pure Java).
- `com.aronmangati.simpldb.parser`: SQL parsing using JSQLParser.
- `com.aronmangati.repl`: Console REPL.
- `com.aronmangati.web`: Spring Boot application and controller.

## Credits
- **JSQLParser** (version 4.9) for SQL parsing.
- AI assistance Grok for design and Jetbrains Junie for implementation.
- By Aron Mang'ati.
