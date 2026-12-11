# Spring Boot Testing Guide & Manual (`TaskManagementSys`)

Welcome! This guide explains **every testing annotation, helper, assertion, and pattern** used in `TaskManagementSys` from the ground up. It is written as both:
1. A **complete walkthrough** of everything currently in `src/test/`.
2. A **reusable manual** you can follow to write tests for any Spring Boot REST API project.

---

## Table of Contents
1. [The Big Picture: How Spring Boot Testing Layers Work](#1-the-big-picture-how-spring-boot-testing-layers-work)
2. [Dependencies & Coverage Setup (`pom.xml`)](#2-dependencies--coverage-setup-pomxml)
3. [How to Run Tests & View Coverage Reports](#3-how-to-run-tests--view-coverage-reports)
4. [Every Annotation Explained (Simple & Clear)](#4-every-annotation-explained-simple--clear)
5. [Every Testing Function & Utility Explained](#5-every-testing-function--utility-explained)
   - [JUnit 5 Assertions](#a-junit-5-assertions)
   - [AssertJ Fluent Assertions](#b-assertj-fluent-assertions)
   - [Mockito (Fake Dependencies)](#c-mockito-fake-dependencies)
   - [MockMvc (Fake HTTP Calls)](#d-mockmvc-fake-http-calls)
   - [Jakarta Bean Validation (`Validator`)](#e-jakarta-bean-validation-validator)
   - [`ReflectionTestUtils`](#f-reflectiontestutils)
6. [Everything You Have Done in This Project's Testing Suite](#6-everything-you-have-done-in-this-projects-testing-suite)
7. [Reusable Playbook: How to Test Any Spring Boot Project Yourself](#7-reusable-playbook-how-to-test-any-spring-boot-project-yourself)
8. [Common Beginner Mistakes & Quick Fixes](#8-common-beginner-mistakes--quick-fixes)

---

## 1. The Big Picture: How Spring Boot Testing Layers Work

In Spring Boot, you do **not** need to boot the entire server and database for every single test. Instead, you test each layer in isolation—fast and cleanly:

| Layer | What It Tests | Annotation Used | Speed |
| :--- | :--- | :--- | :--- |
| **Models & Custom Exceptions** | Plain Java logic, constructors, defaults, `@PrePersist` / `@PreUpdate` methods | Plain JUnit 5 (no Spring/Mockito) | Instant |
| **DTO Validation** | `@NotBlank`, `@Email`, `@Size`, `@FutureOrPresent`, etc. | Plain JUnit 5 + Jakarta `Validator` | Instant |
| **Service Layer** | Business rules (`TaskServiceImpl`, `UserServiceImpl`) with mocked repositories | `@ExtendWith(MockitoExtension.class)` | Very Fast |
| **Controller & Exception Handler** | HTTP routes, status codes, JSON parsing, validation errors, `@RestControllerAdvice` | `@WebMvcTest` + `MockMvc` + `@MockitoBean` | Fast |
| **Repository Layer** *(not yet added here)* | Custom JPA queries & database constraints against an in-memory DB | `@DataJpaTest` | Medium |
| **Full Application** | Everything wired together (`TaskManagementSysApplicationTests`) | `@SpringBootTest` | Slowest |

**Rule of thumb:** Always pick the **lightest** annotation that covers what you want to test.

---

## 2. Dependencies & Coverage Setup (`pom.xml`)

In `pom.xml`, testing is powered by these Spring Boot test starters:
* `spring-boot-starter-test` — Core testing bundle: JUnit 5, Mockito, AssertJ, Hamcrest, and `ReflectionTestUtils`.
* `spring-boot-starter-webmvc-test` — Provides `@WebMvcTest` and `MockMvc` for controller/exception tests.
* `spring-boot-starter-validation-test` — Validation support for tests.
* `spring-boot-starter-data-jpa-test` — Provides `@DataJpaTest` (ready to use if you add repository tests later).
* `jacoco-maven-plugin` (`0.8.12`) — Automatically tracks which lines, branches, and methods your tests executed and generates an HTML/CSV coverage report during `mvn test`.

---

## 3. How to Run Tests & View Coverage Reports

Run these commands from the project root (`TaskManagementSys`):

```powershell
# Run ALL tests and generate the JaCoCo coverage report
.\mvnw.cmd test

# Run ONE specific test class
.\mvnw.cmd test -Dtest=TaskServiceImplTest

# Run ONE specific test method inside a class
.\mvnw.cmd test -Dtest=TaskServiceImplTest#createTask

# Run all tests in a package
.\mvnw.cmd test -Dtest="com.example.TaskManagementSys.controller.*"
```

### Viewing Coverage (JaCoCo)
After running `.\mvnw.cmd test`, open:
* `target/site/jacoco/index.html` in any browser to see green (covered), yellow (partially covered branch), and red (uncovered) lines per class.
* `target/surefire-reports/*.txt` for pass/fail summaries per test class.

> **Important Note on `TaskManagementSysApplicationTests`:**  
> Because `src/main/resources/application.properties` points to local MySQL (`jdbc:mysql://localhost:3306/task_management_sys`) and there is no separate `src/test/resources/application.properties` (with H2), running `@SpringBootTest` requires your local MySQL server to be running.

---

## 4. Every Annotation Explained (Simple & Clear)

### JUnit 5 Annotations (Test Structure)

* **`@Test`**  
  Marks a method as a test case. JUnit runs every `@Test` method independently.
  ```java
  @Test
  void createUser() { ... }
  ```

* **`@BeforeEach`** *(used in `TaskServiceImplTest`, `UserServiceImplTest`, `TaskTest`)*  
  Runs **before every single `@Test`** method in the class. Use it to build fresh test objects (`owner`, `task`, `user`) so changes in one test never leak into the next test.

* **`@BeforeAll`** *(used in `RequestDtoValidationTest`)*  
  Runs **once before all tests** in the class (must be `static`). Used when setup is expensive and safe to share across tests—here, creating the Jakarta `Validator`:
  ```java
  @BeforeAll
  static void setUp() {
      validator = Validation.buildDefaultValidatorFactory().getValidator();
  }
  ```

---

### Mockito Annotations (Unit Testing Services)

* **`@ExtendWith(MockitoExtension.class)`** *(used in `TaskServiceImplTest`, `UserServiceImplTest`)*  
  Enables Mockito in a plain JUnit 5 test class **without starting Spring**. It automatically initializes `@Mock` and `@InjectMocks` fields.

* **`@Mock`**  
  Creates a **fake (dummy) object** of a dependency (e.g., `TaskRepository`, `UserRepository`). By default, its methods do nothing and return empty/default values (`Optional.empty()`, `List.of()`, `false`, `null`) unless you stub them with `when(...)`.

* **`@InjectMocks`**  
  Creates the **real object** you are testing (e.g., `TaskServiceImpl`) and automatically passes your `@Mock` objects into its constructor.
  ```java
  @Mock TaskRepository taskRepository;
  @Mock UserRepository userRepository;
  @InjectMocks TaskServiceImpl taskService; // real service with fake repositories
  ```

---

### Spring Boot Slice & Integration Annotations

* **`@WebMvcTest(SomeController.class)`** *(used in `TaskControllerTest`, `UserControllerTest`, `GlobalExceptionHandlerTest`)*  
  *(Package in Spring Boot 4: `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`)*  
  Starts **only the web layer** (the specified `@RestController`, `@RestControllerAdvice`, Jackson JSON serialization, and Bean Validation). It does **not** load `@Service`, `@Repository`, or the database.
  * You can pass one controller (`@WebMvcTest(TaskController.class)`) or multiple (`@WebMvcTest({UserController.class, TaskController.class})`).

* **`@MockitoBean`** *(used in `TaskControllerTest`, `UserControllerTest`, `GlobalExceptionHandlerTest`)*  
  *(Package: `org.springframework.test.context.bean.override.mockito.MockitoBean`)*  
  Creates a Mockito mock **and registers it inside the Spring `ApplicationContext`**. Because `@WebMvcTest` does not create real `@Service` beans, the controller needs `@MockitoBean TaskService` so Spring can inject it.
  * **Difference between `@Mock` and `@MockitoBean`:**
    * Use `@Mock` when Spring is **not** running (`@ExtendWith(MockitoExtension.class)`).
    * Use `@MockitoBean` when Spring **is** running (`@WebMvcTest` or `@SpringBootTest`).

* **`@Autowired`** *(used on `MockMvc mockMvc`)*  
  Asks Spring to inject the auto-configured `MockMvc` bean into your test class.

* **`@TestPropertySource(properties = "app.show-stack-trace=false")`** *(used in `GlobalExceptionHandlerTest`)*  
  Overrides properties from `application.properties` just for that test class. Here it guarantees `GlobalExceptionHandler` reads `app.show-stack-trace=false` during tests.

* **`@SpringBootTest`** *(used in `TaskManagementSysApplicationTests`)*  
  Boots the **entire** Spring Boot application (all controllers, services, repositories, JPA, datasource) to verify the app starts without wiring/configuration errors.

---

## 5. Every Testing Function & Utility Explained

### A. JUnit 5 Assertions
Imported via `import static org.junit.jupiter.api.Assertions.*;`

| Function | What It Checks | Example from Project |
| :--- | :--- | :--- |
| `assertEquals(expected, actual)` | Values are equal (expected goes **first**) | `assertEquals(10L, result.getId());` |
| `assertTrue(condition)` | Condition is `true` | `assertTrue(result.isEmpty());` |
| `assertNull(value)` | Value is `null` | `assertNull(user.getId());` |
| `assertNotNull(value)` | Value is not `null` | `assertNotNull(user.getCreatedAt());` |
| `assertThrows(Exception.class, () -> ...)` | Code throws the expected exception | `assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskById(99L));` |

---

### B. AssertJ Fluent Assertions
Used in `TaskTest` via `import static org.assertj.core.api.Assertions.assertThat;`

AssertJ reads like English sentences and is often preferred for readability:
* `assertThat(task.getTitle()).isEqualTo("Write report");` — Checks value equality.
* `assertThat(task.getUser()).isSameAs(owner);` — Checks it is the exact same object reference (`==`).
* `assertThat(task.getId()).isNull();` / `.isNotNull()` — Null checks.
* `assertThat(task.getUpdatedAt()).isAfter(LocalDateTime.of(2020, 1, 1, 0, 0));` — Time comparison.

---

### C. Mockito (Fake Dependencies)
Imported via `import static org.mockito.Mockito.*;` and `org.mockito.ArgumentMatchers.*;`

#### 1. Stubbing (Telling a mock how to behave)
* **`when(call).thenReturn(value)`** — Returns a fixed value when called:
  ```java
  when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
  ```
* **`when(call).thenAnswer(invocation -> ...)`** — Dynamically builds a return value from the input argument (great for `save(...)` where the real DB would assign an ID):
  ```java
  when(taskRepository.save(any(Task.class))).thenAnswer(i -> {
      Task t = i.getArgument(0); // grab the Task passed to save()
      ReflectionTestUtils.setField(t, "id", 10L);
      return t;
  });
  ```
* **`when(call).thenThrow(exception)`** — Makes a method returning a value throw an exception:
  ```java
  when(userService.getUserById(99L))
          .thenThrow(new ResourceNotFoundException("User", 99L));
  ```
* **`doThrow(exception).when(mock).voidMethod(...)`** — Same as above, but required for **`void` methods** (because `when(voidCall)` doesn't compile in Java):
  ```java
  doThrow(new BusinessRuleException("Cannot delete user 1 because they still have tasks"))
          .when(userService).deleteUser(1L);
  ```

#### 2. Verification (Checking what happened)
* **`verify(mock).method(...)`** — Fails the test if that exact call didn't happen:
  ```java
  verify(taskRepository).delete(task);
  ```
* **`verify(mock, never()).method(...)`** — Ensures a dangerous or unwanted action did **not** happen (e.g., never save or delete when validation/lookup failed):
  ```java
  verify(taskRepository, never()).save(any(Task.class));
  ```
* **`verifyNoInteractions(mock)`** — Ensures the mock was never called at all:
  ```java
  verifyNoInteractions(taskRepository);
  ```

#### 3. Argument Matchers
* `any()`, `any(Task.class)`, `anyLong()` — Matches any argument of that type.
* `eq(10L)` — Matches an exact value.
  > **Rule:** If a method has 2+ parameters and you use a matcher like `any(...)` for one parameter, you **must** wrap fixed values in `eq(...)` for the other parameters:
  > ```java
  > when(taskService.updateTask(eq(10L), any(TaskUpdateRequestDTO.class)))
  > ```

---

### D. MockMvc (Fake HTTP Calls)
Imported via `MockMvcRequestBuilders.*` and `MockMvcResultMatchers.*`.  
`mockMvc.perform(...)` sends a simulated HTTP request through Spring MVC's `DispatcherServlet` (routing, JSON conversion, `@Valid`, exception handling) **without opening a network port**.

#### 1. Building Requests
* `get("/api/tasks")` / `post("/api/tasks")` / `put("/api/tasks/10")` / `patch("/api/tasks/10")` / `delete("/api/tasks/10")`
* `.param("status", "TODO")` — Adds query parameters (`?status=TODO`).
* `.contentType(MediaType.APPLICATION_JSON)` — Sets `Content-Type: application/json`.
* `.content(""" {"title":"Write report", ...} """)` — Sets the JSON request body using a Java text block.

#### 2. Checking Responses (`.andExpect(...)`)
* **Status checks:**
  * `status().isOk()` → `200`
  * `status().isCreated()` → `201`
  * `status().isNoContent()` → `204`
  * `status().isBadRequest()` → `400`
  * `status().isNotFound()` → `404`
  * `status().isConflict()` → `409`
  * `status().isUnprocessableEntity()` → `422`
  * `status().isInternalServerError()` → `500`
* **JSON body checks (`jsonPath`):**
  * `jsonPath("$.id").value(10)` — Checks root object field `id == 10`.
  * `jsonPath("$.length()").value(2)` — Checks JSON array size is `2`.
  * `jsonPath("$[0].status").value("TODO")` — Checks first element in a JSON array.
  * `jsonPath("$.validationErrors.name").value("Name is required")` — Checks nested map key.
  * `jsonPath("$.stackTrace").doesNotExist()` — Ensures a key is absent from JSON.
  * `jsonPath("$.message").value(containsString("abc"))` — Uses Hamcrest `containsString(...)` for partial text matching.

---

### E. Jakarta Bean Validation (`Validator`)
Used in `RequestDtoValidationTest`:
```java
private Set<String> invalidFields(Object dto) {
    return validator.validate(dto).stream()
            .map(v -> v.getPropertyPath().toString())
            .collect(Collectors.toSet());
}
```
* `validator.validate(dto)` runs all annotations (`@NotBlank`, `@Email`, `@Size`, `@FutureOrPresent`, `@NotNull`, `@Pattern`) on the DTO and returns a `Set<ConstraintViolation<Object>>`.
* Mapping each violation via `getPropertyPath().toString()` gives you the exact set of invalid field names (e.g., `Set.of("name", "email")`), or an empty set when the DTO is valid.

---

### F. `ReflectionTestUtils`
Imported from `org.springframework.test.util.ReflectionTestUtils`.
* Entities like `User` and `Task` intentionally have **no `setId(...)` method** because the database generates `id` via `@GeneratedValue`.
* In unit tests (where there is no database), `ReflectionTestUtils.setField(task, "id", 10L)` sets private fields directly so `task.getId()` returns `10L` instead of `null`.
* Similarly, `TaskTest` uses it to set `updatedAt` to `2020-01-01` before calling `task.onUpdate()` to prove `updatedAt` refreshes while `createdAt` stays unchanged.

---

## 6. Everything You Have Done in This Project's Testing Suite

In `TaskManagementSys`, you built a **11-file, 96-test suite** with **JaCoCo coverage reporting** configured in `pom.xml`.

### Overall Test & Coverage Snapshot *(from existing reports on disk)*
* **Surefire Report (`target/surefire-reports/`)**: **96 tests run — 0 failures, 0 errors, 0 skipped**.
* **JaCoCo Coverage (`target/site/jacoco/jacoco.csv`)**:
  * **Instructions**: `1183 / 1269` (**~93.2%**)
  * **Branches**: `35 / 36` (**~97.2%**)
  * **Lines**: `336 / 370` (**~90.8%**)
  * **100% covered classes**: `TaskController`, `UserController`, `TaskServiceImpl`, `UserServiceImpl`, `Task`, `User`, `Priority`, `TaskStatus`, `UserResponseDTO`, `TaskResponseDTO`, `UserRequestDTO`, `TaskUpdateRequestDTO`, `UserPatchRequestDTO`, `TaskPatchRequestDTO`, `ResourceNotFoundException`, `DuplicateResourceException`, and `BusinessRuleException`.

### Summary Table (All 11 Test Files)

| Test File | Type | Tests | Focus |
| :--- | :--- | :---: | :--- |
| [TaskControllerTest.java](file:///d:/Internships/Growfin/TaskManagementSys/src/test/java/com/example/TaskManagementSys/controller/TaskControllerTest.java) | `@WebMvcTest` | 9 | All `/api/tasks` REST endpoints |
| [UserControllerTest.java](file:///d:/Internships/Growfin/TaskManagementSys/src/test/java/com/example/TaskManagementSys/controller/UserControllerTest.java) | `@WebMvcTest` | 6 | All `/api/users` REST endpoints |
| [TaskServiceImplTest.java](file:///d:/Internships/Growfin/TaskManagementSys/src/test/java/com/example/TaskManagementSys/service/impl/TaskServiceImplTest.java) | Mockito Unit | 15 | Task business logic & repository mocking |
| [UserServiceImplTest.java](file:///d:/Internships/Growfin/TaskManagementSys/src/test/java/com/example/TaskManagementSys/service/impl/UserServiceImplTest.java) | Mockito Unit | 14 | User business logic, duplicate email & delete guard |
| [GlobalExceptionHandlerTest.java](file:///d:/Internships/Growfin/TaskManagementSys/src/test/java/com/example/TaskManagementSys/exception/GlobalExceptionHandlerTest.java) | `@WebMvcTest` | 10 | Central HTTP error responses (`400`, `404`, `409`, `422`, `500`) |
| [CustomExceptionsTest.java](file:///d:/Internships/Growfin/TaskManagementSys/src/test/java/com/example/TaskManagementSys/exception/CustomExceptionsTest.java) | Plain JUnit | 5 | Custom exception messages & `RuntimeException` inheritance |
| [RequestDtoValidationTest.java](file:///d:/Internships/Growfin/TaskManagementSys/src/test/java/com/example/TaskManagementSys/dto/request/RequestDtoValidationTest.java) | Jakarta Validator | 25 | Bean Validation rules + getters/setters for all 5 request DTOs |
| [ResponseDtoTest.java](file:///d:/Internships/Growfin/TaskManagementSys/src/test/java/com/example/TaskManagementSys/dto/response/ResponseDtoTest.java) | Plain JUnit | 4 | Constructors, getters & setters for `UserResponseDTO` & `TaskResponseDTO` |
| [TaskTest.java](file:///d:/Internships/Growfin/TaskManagementSys/src/test/java/com/example/TaskManagementSys/model/TaskTest.java) | Plain JUnit + AssertJ | 4 | Default `TODO` status, `onCreate()`, `onUpdate()`, setters |
| [UserTest.java](file:///d:/Internships/Growfin/TaskManagementSys/src/test/java/com/example/TaskManagementSys/model/UserTest.java) | Plain JUnit | 3 | Constructor, `onCreate()`, setters |
| [TaskManagementSysApplicationTests.java](file:///d:/Internships/Growfin/TaskManagementSys/src/test/java/com/example/TaskManagementSys/TaskManagementSysApplicationTests.java) | `@SpringBootTest` | 1 | Full Spring application context startup smoke test |

---

### Detailed Breakdown of What You Tested in Each Area

1. **Controllers (`TaskControllerTest` & `UserControllerTest`)**
   * **`TaskControllerTest` (9 tests):** Verified `POST /api/tasks` (`201 Created`), all 4 `GET /api/tasks` routing variants (no filters, `status` only, `userId` only, both `status` and `userId`), `GET /api/tasks/{id}` (`200 OK`), `PUT /api/tasks/{id}`, `PATCH /api/tasks/{id}`, and `DELETE /api/tasks/{id}` (`204 No Content`), checking both JSON response fields and `verify(taskService)` calls.
   * **`UserControllerTest` (6 tests):** Verified `POST /api/users` (`201 Created`), `GET /api/users`, `GET /api/users/{id}`, `PUT /api/users/{id}`, `PATCH /api/users/{id}`, and `DELETE /api/users/{id}` (`204 No Content`).

2. **Services (`TaskServiceImplTest` & `UserServiceImplTest`)**
   * **`TaskServiceImplTest` (15 tests):** Covered task creation (valid user + missing user throwing `ResourceNotFoundException` without calling `save`), `getTaskById` (found & not found), all 5 branches of `getTasks` (all tasks, by status, by user, by user+status, unknown user throwing 404 before querying tasks), `updateTask` (found & not found), `patchTask` (all fields with title trimming + empty patch keeping old values), and `deleteTask` (found & not found without calling `delete`).
   * **`UserServiceImplTest` (14 tests):** Covered `createUser` (success + duplicate email throwing `DuplicateResourceException`), `getUserById` (found & not found), `getAllUsers`, `updateUser` (success + duplicate email on another user ID), `patchUser` (name-only with trimming and verifying email check is skipped, name+email, empty patch, duplicate email), and `deleteUser` (success when user has no tasks, `BusinessRuleException` when tasks exist so `delete` is never called, and `ResourceNotFoundException` verifying `taskRepository` is untouched).

3. **Exception Handling (`GlobalExceptionHandlerTest` & `CustomExceptionsTest`)**
   * **`GlobalExceptionHandlerTest` (10 tests):** Tested every `@ExceptionHandler` in `GlobalExceptionHandler` with `app.show-stack-trace=false`: `404` (`ResourceNotFoundException` + `stackTrace` absent), `409` (`DuplicateResourceException` & `DataIntegrityViolationException`), `422` (`BusinessRuleException`), `400` (`MethodArgumentNotValidException` returning `validationErrors`, malformed JSON, invalid enum value `URGENT`, non-numeric path ID `/api/users/abc`, invalid `status` query param `FINISHED`), and `500` (generic `RuntimeException` hiding internal error text).
   * **`CustomExceptionsTest` (5 tests):** Tested constructor messages (including `"Task not found with id: 5"`) and `RuntimeException` inheritance for all 3 custom exceptions.

4. **DTOs & Validation (`RequestDtoValidationTest` & `ResponseDtoTest`)**
   * **`RequestDtoValidationTest` (25 tests):** Tested valid inputs, blank/null fields, length limits (`>100` for name/title, `>255` for email, `>500` for description), past vs today's due date (`@FutureOrPresent` on `TaskRequestDTO`, past date allowed on `TaskUpdateRequestDTO`), empty vs invalid `PATCH` DTOs (blank strings failing `@Pattern`), plus getters/setters.
   * **`ResponseDtoTest` (4 tests):** Verified all-arg constructors, no-arg constructors, getters, and setters for `UserResponseDTO` and `TaskResponseDTO`.

5. **Domain Entities (`TaskTest` & `UserTest`) & Smoke Test**
   * **`TaskTest` (4 tests) & `UserTest` (3 tests):** Tested default `TaskStatus.TODO`, field storage, setters, and lifecycle callbacks `onCreate()` (sets `createdAt` & `updatedAt`) and `onUpdate()` (refreshes `updatedAt` while preserving `createdAt`).
   * **`TaskManagementSysApplicationTests` (1 test):** Verified Spring context startup (`contextLoads()`).

---

### What Is Currently Missing (Good Next Practice for You!)
1. **Repository Tests (`@DataJpaTest`)**: `TaskRepository` and `UserRepository` queries (`existsByEmailIgnoreCase`, `existsByEmailIgnoreCaseAndIdNot`, `findByStatus`, `findByUserId`, `findByUserIdAndStatus`, `existsByUserId`) are not tested against a real/H2 database yet.
2. **Stack Trace Branch in `GlobalExceptionHandler`**: `app.show-stack-trace=true` is not tested yet (lines 124–128 uncovered; 4 lines / 1 branch missed).
3. **`ErrorResponseDTO`**: Currently unused by `GlobalExceptionHandler` (which returns `Map<String, Object>`), so it has 0% test coverage (27 lines / 14 methods missed).
4. **Minor Gaps**: `TaskRequestDTO()` no-arg constructor is untested (1 line/method), and `TaskServiceImpl.patchTask` / `UserServiceImpl.patchUser` do not have dedicated "ID not found" tests (though `findTaskOrThrow` / `findUserOrThrow` are already covered by other tests).
5. **Database-Independent Integration Tests**: Adding H2 in `test` scope + `src/test/resources/application.properties` would allow `@SpringBootTest` and end-to-end `MockMvc` tests to run even without local MySQL.

---

## 7. Reusable Playbook: How to Test Any Spring Boot Project Yourself

Whenever you build a new Spring Boot feature (say, an `Order` API), follow this exact **5-step checklist**:

### Step 1: Test Your Models & Custom Exceptions (Plain JUnit)
* Verify constructor defaults (e.g., default status = `TODO` or `PENDING`).
* Verify `@PrePersist` / `@PreUpdate` helper methods if package-accessible.
* Verify custom exception messages.

### Step 2: Test Your Request DTO Validation (Jakarta `Validator`)
For every field with validation annotations, test:
* **Valid input** → 0 violations.
* **Blank / null** (`@NotBlank`, `@NotNull`) → violation on that field.
* **Boundary length** (`max + 1` characters for `@Size(max = ...)`).
* **Format rules** (`@Email`, `@Pattern`, `@FutureOrPresent` with yesterday vs today).
* **PATCH DTOs** → empty DTO (`new XxxPatchDTO()`) must be valid, while blank strings (`"   "`) should fail `@Pattern(regexp = ".*\\S.*")`.

### Step 3: Test Your Service Implementation (`@ExtendWith(MockitoExtension.class)`)
Mirror every `if / else` and `.orElseThrow(...)` branch in your service:
* **Happy path** for Create, GetById, GetAll/Filtered, Update (`PUT`), Partial Update (`PATCH`), Delete.
* **Not-found path** (`findById` returns `Optional.empty()` → `assertThrows(ResourceNotFoundException.class, ...)` + `verify(repo, never()).save/delete(...)`).
* **Duplicate / Conflict path** (`existsBy...` returns `true` → `DuplicateResourceException`).
* **Business rule block** (e.g., cannot delete parent with children → `BusinessRuleException`).
* **Conditional logic** (e.g., in `PATCH`, verify email uniqueness check is *skipped* if email wasn't sent!).

### Step 4: Test Your Controllers & Global Exception Handler (`@WebMvcTest` + `MockMvc` + `@MockitoBean`)
For every controller endpoint:
* Verify URL path, HTTP method (`POST`/`GET`/`PUT`/`PATCH`/`DELETE`), query params, and path variables.
* Verify HTTP status code (`201`, `200`, `204`) and key JSON response fields (`jsonPath`).
* In a dedicated `GlobalExceptionHandlerTest`, verify every `@ExceptionHandler` returns the right status and JSON error structure (`400`, `404`, `409`, `422`, `500`), including malformed JSON and invalid enum values.

### Step 5: Test Repositories & Full Flow (Recommended for Production Projects)
* Add `h2` (`<scope>test</scope>`) to `pom.xml` so tests don't depend on local MySQL.
* Write `@DataJpaTest` tests for custom `@Query` or derived Spring Data query methods (`findBy...`, `existsBy...`).
* Add at least one `@SpringBootTest` + `@AutoConfigureMockMvc` end-to-end test that creates → fetches → updates → deletes via HTTP against the in-memory DB.

---

## 8. Common Beginner Mistakes & Quick Fixes

| Mistake | Why It Happens | How to Fix |
| :--- | :--- | :--- |
| `NullPointerException` on `entity.getId()` in unit tests | No database ran, so `@GeneratedValue` never assigned an ID | Use `ReflectionTestUtils.setField(entity, "id", 1L);` |
| Mockito `InvalidUseOfMatchersException` | Mixed raw values and `any()` in the same `when(...)` call | Wrap raw values in `eq(...)`: `when(svc.update(eq(1L), any()))` |
| Controller test fails with `NoSuchBeanDefinitionException` for Service | `@WebMvcTest` only loads Controllers, not Services | Add `@MockitoBean MyService myService;` in the test class |
| `when(mock.voidMethod()).thenThrow(...)` won't compile | Java doesn't allow `void` expressions inside `when(...)` | Use `doThrow(ex).when(mock).voidMethod(...);` |
| Tests pass locally but fail on another laptop / CI | `@SpringBootTest` connects to local MySQL | Add H2 in `test` scope + `src/test/resources/application.properties` |
| `No tests found` or method skipped | Using JUnit 4 `@Test` (`org.junit.Test`) instead of JUnit 5 | Always import `org.junit.jupiter.api.Test` |
