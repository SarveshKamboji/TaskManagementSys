# Task Management System

A RESTful Task Management System developed using **Java and Spring Boot** to manage users and their assigned tasks through CRUD operations, business validations, and centralized exception handling.

---

## 1. Project Overview

The Task Management System is a backend application that allows users to create and manage tasks efficiently.

Each task is associated with a particular user. The application provides functionalities to create, retrieve, update, partially update, and delete users and tasks.

It also implements business rules to maintain consistency between users and their assigned tasks.

The application follows a layered architecture to separate responsibilities and make the code easier to maintain.

## 2. Objectives

- Develop RESTful APIs using Spring Boot.
- Implement CRUD operations for users and tasks.
- Understand Spring Boot layered architecture.
- Implement Dependency Injection and Inversion of Control.
- Manage application data using in-memory storage.
- Implement input validation and exception handling.
- Apply business rules while managing users and tasks.
- Test APIs using Postman.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core programming language |
| Spring Boot | Backend application development |
| Spring Web | REST API development |
| Spring Validation | Request validation |
| Maven | Dependency management and build tool |
| Postman | API testing |
| ConcurrentHashMap | In-memory data storage |
| AtomicLong | Unique ID generation |
| Apache Tomcat | Embedded web server |
| IntelliJ IDEA | Development environment |

## 4. Application Architecture

The project follows a layered architecture.

```text
             CLIENT
            (Postman)
                |
                v
        CONTROLLER LAYER
       UserController
       TaskController
                |
                v
         SERVICE LAYER
        UserService
        TaskService
                |
                v
       REPOSITORY LAYER
       UserRepository
       TaskRepository
                |
                v
         IN-MEMORY STORAGE
        ConcurrentHashMap
                |
                v
          MODEL LAYER
          User Model
          Task Model
```

### Explanation of Layers

**1. Controller Layer**

- Handles incoming HTTP requests.
- Defines REST API endpoints.
- Accepts request data.
- Returns appropriate HTTP responses using ResponseEntity.

**2. Service Layer**

- Contains the application's business logic.
- Performs validations and business rule checks.
- Communicates with repository classes.
- Handles user and task management operations.

**3. Repository Layer**

- Manages data storage and retrieval.
- Uses ConcurrentHashMap to store users and tasks.
- Provides methods to save, retrieve, update, and delete records.

**4. Model Layer**

- Defines the structure of application objects.
- Contains User and Task classes.
- Represents the data handled by the application.

**5. DTO Layer**

- Uses Data Transfer Objects to receive request data.
- Separates incoming API request structures from model objects.

## 5. Project Structure

```text
Task_Management_System/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/task_management_system/
│       │       │
│       │       ├── TaskManagementSystemApplication.java
│       │       │
│       │       ├── controller/
│       │       │   ├── UserController.java
│       │       │   └── TaskController.java
│       │       │
│       │       ├── service/
│       │       │   ├── UserService.java
│       │       │   └── TaskService.java
│       │       │
│       │       ├── repository/
│       │       │   ├── UserRepository.java
│       │       │   └── TaskRepository.java
│       │       │
│       │       ├── model/
│       │       │   ├── User.java
│       │       │   ├── Task.java
│       │       │   └── TaskStatus.java
│       │       │
│       │       ├── dto/
│       │       │   └── TaskRequest.java
│       │       │
│       │       └── exception/
│       │           ├── ResourceNotFoundException.java
│       │           ├── DuplicateResourceException.java
│       │           └── GlobalExceptionHandler.java
│       │
│       └── resources/
│           └── application.properties
│
├── pom.xml
└── README.md
```

## 6. Functionalities

### User Management

- Create a new user.
- Retrieve all users.
- Retrieve a user using their ID.
- Update user details.
- Partially update user details.
- Delete a user.

### Task Management

- Create a new task.
- Retrieve all tasks.
- Retrieve a task using its ID.
- Update task details.
- Partially update task details.
- Delete a task.
- Retrieve tasks based on their status.
- Retrieve tasks assigned to a particular user.

## 7. Task Status Management

The application uses an enum called `TaskStatus` to represent task statuses.

The supported statuses are:

| Status | Description |
|---|---|
| PENDING | Task has not been started |
| IN_PROGRESS | Task is currently being worked on |
| COMPLETED | Task has been completed |

Using an enum ensures that only predefined task statuses are accepted.

## 8. Business Rules

The application implements the following business rules:

1. Every user must have a unique ID.
2. Every task must have a unique ID.
3. A task must be assigned to an existing user.
4. Users cannot be deleted if they have tasks with PENDING status.
5. Users cannot be deleted if they have tasks with IN_PROGRESS status.
6. Users can be deleted if all their associated tasks are COMPLETED.
7. Invalid user or task IDs must return appropriate exceptions.
8. Required fields must contain valid values.

## 9. REST API Documentation

All endpoints use the base URL:

`http://localhost:8080`

### User APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users` | Create a user |
| GET | `/api/users` | Retrieve all users |
| GET | `/api/users/{id}` | Retrieve user by ID |
| PUT | `/api/users/{id}` | Update user |
| PATCH | `/api/users/{id}` | Partially update user |
| DELETE | `/api/users/{id}` | Delete user |

### Task APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks` | Create a task |
| GET | `/api/tasks` | Retrieve all tasks |
| GET | `/api/tasks/{id}` | Retrieve task by ID |
| PUT | `/api/tasks/{id}` | Update task |
| PATCH | `/api/tasks/{id}` | Partially update task |
| DELETE | `/api/tasks/{id}` | Delete task |
| GET | `/api/tasks/status/{status}` | Retrieve tasks by status |
| GET | `/api/tasks/user/{userId}` | Retrieve tasks by user ID |

## 10. Sample API Request

### Create User

**POST** `/api/users`

```json
{
  "name": "John",
  "email": "john@gmail.com"
}
```

### Create Task

**POST** `/api/tasks`

```json
{
  "title": "Complete Spring Boot Project",
  "description": "Develop REST APIs",
  "status": "PENDING",
  "userId": 1
}
```

The task is created only if the specified user exists.

## 11. Validation

The application uses Spring Boot validation annotations to validate incoming request data.

Examples include:

- `@NotNull` – Ensures a value is not null.
- `@NotBlank` – Ensures a string is not null, empty, or whitespace only.
- `@Valid` – Triggers validation on request objects.

Invalid requests are handled appropriately rather than allowing invalid data into the application.

## 12. Exception Handling

The application implements centralized exception handling using `@RestControllerAdvice`.

Important components:

**ResourceNotFoundException**

Handles cases where a requested user or task does not exist.

**DuplicateResourceException**

Handles duplicate resource creation.

**GlobalExceptionHandler**

- Handles exceptions centrally.
- Uses `@ExceptionHandler` to identify specific exceptions.
- Returns meaningful error messages.
- Provides appropriate HTTP status codes.

## 13. HTTP Status Codes

| Status Code | Meaning |
|---|---|
| 200 OK | Request completed successfully |
| 201 CREATED | Resource created successfully |
| 204 NO CONTENT | Resource deleted successfully |
| 400 BAD REQUEST | Invalid request data |
| 404 NOT FOUND | Requested resource does not exist |
| 409 CONFLICT | Duplicate resource or business rule violation |
| 500 INTERNAL SERVER ERROR | Unexpected server error |

## 14. Data Storage Mechanism

This project uses Java's `ConcurrentHashMap` for in-memory storage instead of an external database.

**ConcurrentHashMap**

- Stores users and tasks as key-value pairs.
- Uses unique IDs as keys.
- Supports concurrent access to individual map operations.

**AtomicLong**

- Generates unique IDs automatically.
- Provides thread-safe ID generation.
- Avoids manual ID assignment.

**Important:** The application does not use a database, JPA, Hibernate, or `@Entity` annotations.

Since data is stored in memory, all users and tasks are lost when the application is restarted.

## 15. Important Spring Boot Concepts Implemented

| Concept | Purpose |
|---|---|
| `@SpringBootApplication` | Main application configuration and startup |
| `@RestController` | Creates REST controllers |
| `@RequestMapping` | Defines base API paths |
| `@GetMapping` | Handles GET requests |
| `@PostMapping` | Handles POST requests |
| `@PutMapping` | Handles PUT requests |
| `@PatchMapping` | Handles PATCH requests |
| `@DeleteMapping` | Handles DELETE requests |
| `@Service` | Marks service-layer components |
| `@Repository` | Marks repository components |
| `@Component` | Registers a Spring-managed component |
| `@Autowired` / Constructor Injection | Injects dependencies |
| `@Valid` | Triggers request validation |
| `@RestControllerAdvice` | Centralized exception handling |
| `ResponseEntity` | Controls HTTP responses |
| `@PathVariable` | Extracts values from URL paths |
| `@RequestBody` | Reads JSON request bodies |

## 16. Application Execution Flow

When a client sends an HTTP request:

1. The request reaches the appropriate controller.
2. The controller receives the request data.
3. The controller calls the corresponding service method.
4. The service performs business logic and validation.
5. The service communicates with the repository.
6. The repository accesses the in-memory storage.
7. The result travels back through the service and controller.
8. The controller returns the appropriate HTTP response to the client.

If an exception occurs, the GlobalExceptionHandler handles it and returns an appropriate error response.

## 17. How to Run the Project

### Prerequisites

- Java JDK
- IntelliJ IDEA
- Maven
- Postman

### Steps

**Step 1:** Clone or download the project.

**Step 2:** Open the project in IntelliJ IDEA.

**Step 3:** Allow Maven to download all required dependencies.

**Step 4:** Run the main application class:

`TaskManagementSystemApplication.java`

**Step 5:** The Spring Boot application starts on:

`http://localhost:8080`

**Step 6:** Open Postman and test the available REST API endpoints.

## 18. Configuration

The `application.properties` file contains application-level configuration.

```properties
spring.application.name=Task_Management_System
server.port=8080
```

## 19. Testing

The REST APIs can be tested using Postman.

Testing includes:

- Creating users and tasks.
- Retrieving users and tasks.
- Updating and partially updating records.
- Deleting users and tasks.
- Testing invalid IDs.
- Testing duplicate user creation.
- Assigning tasks to non-existing users.
- Testing user deletion restrictions.
- Testing invalid request data.

## 20. Limitations

- Data is stored only in memory.
- Data is lost whenever the application restarts.
- No external database integration is implemented.
- Authentication and authorization are not implemented.

## 21. Future Enhancements

- Integrate PostgreSQL or MySQL for persistent storage.
- Implement Spring Data JPA.
- Add authentication and authorization using Spring Security.
- Introduce pagination and sorting.
- Develop a frontend interface.
- Add automated unit and integration tests.

## 22. Conclusion

The Task Management System demonstrates the practical implementation of Java and Spring Boot concepts through REST API development.

It provides hands-on experience with layered architecture, Dependency Injection, Inversion of Control, CRUD operations, in-memory data management, request validation, business logic implementation, and centralized exception handling.

The project establishes a foundation for developing scalable backend applications using Spring Boot.
