# First Java CRUD - REST API Extension

A Spring Boot Customer management application exposing both a Thymeleaf web interface and a JSON REST API backed by a shared H2/JPA database.

## Student Information

- **Student ID:** `74378`
- **GitHub Username:** `vistula-team-project-74378`
- **Repository:** https://github.com/vistula-team-project-74378/First-Java-CRUD-REST

## Running the Application

Requirements: Java 21 (Maven Wrapper `mvnw.cmd` / `./mvnw` is included).

```bash
# Run automated tests
./mvnw test

# Start the application on http://localhost:8080
./mvnw spring-boot:run
```

On Windows PowerShell / CMD:
```cmd
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

- **Web GUI:** http://localhost:8080/
- **Swagger UI:** http://localhost:8080/swagger-ui.html

## API Endpoints

| Method | Endpoint | Description | Status Codes |
| --- | --- | --- | --- |
| `GET` | `/api/customers` | Get all customers | `200 OK` |
| `GET` | `/api/customers?name=John` | Filter customers by name | `200 OK` |
| `GET` | `/api/customers/{id}` | Get a customer by ID | `200 OK`, `404 Not Found` |
| `POST` | `/api/customers` | Create a new customer | `201 Created`, `400 Bad Request` |
| `PUT` | `/api/customers/{id}` | Update an existing customer | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `DELETE` | `/api/customers/{id}` | Delete a customer | `204 No Content`, `404 Not Found` |
| `GET` | `/api/info` | Application and student metadata | `200 OK` |
| `GET` | `/api/customers/statistics` | Dynamic customer count + contributor ID (PR) | `200 OK` |

## Example API Requests (`curl`)

```bash
# Application info
curl http://localhost:8080/api/info

# Get all customers
curl http://localhost:8080/api/customers

# Filter by name
curl "http://localhost:8080/api/customers?name=John"

# Create customer
curl -i -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Maria","lastName":"Wisniewska","email":"maria.w@example.com"}'

# Update customer
curl -i -X PUT http://localhost:8080/api/customers/4 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Maria","lastName":"Kaminska","email":"maria.k@example.com"}'

# Delete customer
curl -i -X DELETE http://localhost:8080/api/customers/4

# Trigger 404 Not Found
curl -i http://localhost:8080/api/customers/9999

# Statistics endpoint
curl http://localhost:8080/api/customers/statistics
```

## Documentation Screenshots

Screenshots of the running application, CRUD operations, filtering, error responses, and statistics endpoint are stored in [`doc/`](doc/).

## Pull Requests (Team Collaboration)

- **Incoming Pull Request (merged into this repository):** https://github.com/vistula-team-project-74378/First-Java-CRUD-REST/pull/1
- **Outgoing Pull Request (merged into partner's repository):** https://github.com/vistula-team-project-72564/First-Java-CRUD-REST/pull/1
