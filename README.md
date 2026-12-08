# Task Management System

## 1. Project Overview

The Task Management System is a RESTful web application developed using Spring Boot. It helps manage users and their assigned tasks efficiently.

The application allows users to create, view, update, delete, and manage tasks based on their status.

This project follows a layered architecture and uses in-memory storage to manage data without requiring a database.

## 2. Technologies Used

- **Programming Language:** Java
- **Framework:** Spring Boot
- **API Development:** RESTful APIs
- **Dependency Management:** Maven
- **Testing Tool:** Postman
- **Data Storage:** Java Collections (ConcurrentHashMap)
- **Server:** Embedded Apache Tomcat

## 3. Project Architecture

The application follows a layered architecture.

```text
        Client (Postman)
               |
               v
        Controller Layer
               |
               v
          Service Layer
               |
               v
        Repository Layer
               |
               v
           Model Layer
```

### Layers

- **Controller:** Handles incoming HTTP requests and sends responses.
- **Service:** Contains business logic and validation.
- **Repository:** Manages in-memory data storage and retrieval.
- **Model:** Defines User and Task objects.

## 4. Features

### User Management
- Create a new user.
- Retrieve all users.
- Retrieve a user by ID.
- Update user details.
- Delete a user.
- Prevent deletion of users who have pending or in-progress tasks.

### Task Management
- Create a new task.
- Retrieve all tasks.
- Retrieve a task by ID.
- Update task details.
- Delete a task.
- Assign tasks to existing users.
- Manage task statuses.

### Task Status

The application supports three task statuses:

- PENDING
- IN_PROGRESS
- COMPLETED

## 5. Business Rules and Validations

- Each user must have a unique user ID.
- Each task must have a unique task ID.
- A task can only be assigned to an existing user.
- Required fields must not be null or blank.
- Users cannot be deleted if they have tasks in PENDING or IN_PROGRESS status.
- Users can be deleted when all their tasks are COMPLETED.
- Invalid resource requests return appropriate HTTP error responses.

## 6. Exception Handling

The application uses centralized exception handling through `@RestControllerAdvice`.

Custom exceptions include:

- `ResourceNotFoundException` – Handles resources that do not exist.
- `DuplicateResourceException` – Handles duplicate resource creation.
- `GlobalExceptionHandler` – Handles exceptions centrally and returns meaningful error responses.

## 7. REST API Endpoints

### Task Management

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks` | Create a task |
| GET | `/api/tasks` | Get all tasks |
| GET | `/api/tasks/{id}` | Get task by ID |
| PUT | `/api/tasks/{id}` | Update a task |
| DELETE | `/api/tasks/{id}` | Delete a task |

### User Management

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users` | Create a user |
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| PUT | `/api/users/{id}` | Update a user |
| DELETE | `/api/users/{id}` | Delete a user |

## 8. HTTP Status Codes

| Status Code | Description |
|---|---|
| 200 OK | Request successful |
| 201 CREATED | Resource created successfully |
| 204 NO CONTENT | Resource deleted successfully |
| 400 BAD REQUEST | Invalid input |
| 404 NOT FOUND | Resource not found |
| 409 CONFLICT | Duplicate resource or business rule conflict |
| 500 INTERNAL SERVER ERROR | Unexpected server error |

## 9. Project Structure

```text
Task_Management_System/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/growfin/taskmanagement/
│       │       │
│       │       ├── TaskManagementApplication.java
│       │       │
│       │       ├── controller/
│       │       ├── service/
│       │       ├── repository/
│       │       ├── model/
│       │       ├── dto/
│       │       └── exception/
│       │
│       └── resources/
│           └── application.properties
│
├── pom.xml
└── README.md
```

## 10. Configuration

The application configuration is maintained in `application.properties`.

```properties
spring.application.name=Task_Management_System
server.port=8080
```

## 11. How to Run the Project

### Prerequisites

- Java Development Kit (JDK)
- IntelliJ IDEA or Eclipse
- Maven
- Postman

### Steps

1. Clone or download the project.
2. Open the project in IntelliJ IDEA.
3. Wait for Maven dependencies to load.
4. Run `TaskManagementApplication.java`.
5. The Spring Boot application starts on port 8080.
6. Open Postman and test the REST API endpoints.

**Base URL:**

```text
http://localhost:8080
```

## 12. Data Storage

This project uses `ConcurrentHashMap` for storing users and tasks in memory.

No external database, JPA, Hibernate, or `@Entity` annotations are used.

**Note:** Since the application uses in-memory storage, all stored data will be lost when the application restarts.

## 13. Conclusion

The Task Management System demonstrates the practical implementation of Java and Spring Boot concepts, including REST API development, dependency injection, inversion of control, layered architecture, data validation, custom exceptions, and centralized exception handling.

The project provides a simple and efficient approach to managing users and their tasks while maintaining business rules and data consistency.
