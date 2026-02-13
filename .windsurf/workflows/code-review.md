---
description: Code review workflow for events-faas-ms Spring Boot microservice
---

# Code Review Workflow for events-faas-ms

This workflow provides a comprehensive code review checklist tailored to the events-faas-ms repository patterns and conventions.

---

## 1. Pre-Review Setup

1. Identify the files changed and their module (controller, service, repository, dto, model, config, util, exception)
2. Understand the feature/bug context from the PR description or commit messages
3. Check if related tests exist in `src/test/`

---

## 2. Architecture & Design Review

### Layer Separation
- [ ] Controllers only handle HTTP concerns (request/response mapping, validation annotations)
- [ ] Business logic resides in Service classes, not Controllers
- [ ] Repository interfaces extend Spring Data MongoDB repositories
- [ ] DTOs are used for API request/response, Models for persistence

### Dependency Injection
- [ ] Constructor injection is used (no `@Autowired` on fields)
- [ ] Services are annotated with `@Service`
- [ ] Controllers are annotated with `@RestController`
- [ ] Repositories are annotated with `@Repository` (if custom implementation)

### Naming Conventions
- [ ] Controllers: `*Controller.java` with `@RequestMapping("/<resource>")`
- [ ] Services: `*Service.java`
- [ ] Repositories: `*Repository.java`
- [ ] DTOs: `*Dto.java`
- [ ] Models: Singular noun (e.g., `Action`, `Policy`, `CatalogDetail`)

---

## 3. Controller Review

### Endpoint Design
- [ ] RESTful naming: plural nouns for collections (`/actions`, `/policies`)
- [ ] Proper HTTP methods: GET (read), POST (create), PUT (update), DELETE (delete)
- [ ] Path variables use `@PathVariable` with descriptive names (e.g., `actionId`, `policyId`)
- [ ] Query parameters use `@RequestParam` with `required = false` where appropriate

### Security & Permissions
- [ ] `@RequiresPermissions` annotation present on all endpoints
- [ ] Correct permission IDs from `PermissionIdConstants` used
- [ ] Permission granularity matches operation (READ, CREATE, UPDATE, DELETE, PROMOTION)

### Request/Response
- [ ] `@Valid` annotation on `@RequestBody` parameters for DTO validation
- [ ] Appropriate `HttpStatus` codes returned:
  - `201 CREATED` for POST creating resources
  - `200 OK` for successful GET/PUT
  - `204 NO_CONTENT` for DELETE
- [ ] `ResponseEntity` used for all responses

### Logging
- [ ] Logger declared as `private static final Logger logger = LoggerFactory.getLogger(ClassName.class)`
- [ ] Entry logging with request context (IDs, key parameters)
- [ ] Avoid logging sensitive data (passwords, tokens, PII)

**Example Pattern:**
```java
@RequiresPermissions(permissionIds = { PermissionIdConstants.ACTIONS_CREATE })
@PostMapping
public ResponseEntity<Action> createAction(@Valid @RequestBody ActionDto actionDto) {
    logger.info("REST request to create action: {}", actionDto.getName());
    Action result = actionService.createAction(actionDto);
    return ResponseEntity.status(HttpStatus.CREATED).body(result);
}
```

---

## 4. Service Review

### Transaction Management
- [ ] `@Transactional` on class or methods that modify data
- [ ] `@Transactional(rollbackFor = Exception.class)` for operations requiring rollback
- [ ] Read-only operations can use `@Transactional(readOnly = true)`

### Business Logic
- [ ] Validation logic before persistence operations
- [ ] Proper use of `Optional` - avoid `.get()` without `.isPresent()` check
- [ ] Use `orElseThrow()` with appropriate exception

### Exception Handling
- [ ] Throw domain-specific exceptions:
  - `ResourceNotFoundException` - when entity not found
  - `InvalidOperationException` - for business rule violations
  - `InvalidActionException` - for invalid action types
  - `CreateOperationException` - for creation failures
  - `InsufficientPermissionsException` - for authorization failures
- [ ] Exception messages are descriptive and include relevant IDs

### Audit Fields
- [ ] `createdAt`, `createdBy` set on create operations
- [ ] `updatedAt`, `updatedBy` set on update operations
- [ ] Use `ApplicationUtility.getCurrentUserEmail()` for user context

### Event Notifications
- [ ] `EventNotificationService.sendNotification()` called for CRUD operations
- [ ] Correct `NotificationOperation` enum used (CREATE, UPDATE, DELETE)
- [ ] Correct `EntityType` enum used (ACTION, POLICY, CATALOG, etc.)

**Example Pattern:**
```java
@Transactional
public Action createAction(ActionDto dto) {
    Action action = mapToEntity(dto);
    action.setCreatedAt(Instant.now());
    action.setCreatedBy(ApplicationUtility.getCurrentUserEmail());
    
    Action saved = actionRepository.save(action);
    
    eventNotificationService.sendNotification(new EventNotification(
        NotificationOperation.CREATE,
        EntityType.ACTION,
        "Action created: " + saved.getName(),
        Map.of("entityIds", List.of(saved.getId()))
    ));
    
    return saved;
}
```

---

## 5. Repository Review

### Query Methods
- [ ] Follow Spring Data naming conventions (`findBy*`, `existsBy*`, `deleteBy*`)
- [ ] Custom queries use `@Query` annotation with proper MongoDB syntax
- [ ] Pagination supported via `Pageable` parameter where needed

### Index Considerations
- [ ] Frequently queried fields should have indexes (check MongoDB config)
- [ ] Compound indexes for multi-field queries

---

## 6. DTO & Model Review

### DTOs
- [ ] Use `@Valid` and Jakarta validation annotations:
  - `@NotNull`, `@NotBlank`, `@NotEmpty`
  - `@Size(min, max)`
  - `@Min`, `@Max`
  - `@Pattern` for regex validation
- [ ] Custom validators in `validations/` package where needed
- [ ] Lombok `@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor` used appropriately

### Models
- [ ] MongoDB `@Document` annotation with collection name
- [ ] `@Id` on primary key field
- [ ] Proper field types (use `Long` for IDs, `Instant` for timestamps)
- [ ] `@Indexed` on frequently queried fields

---

## 7. Configuration Review

### Security
- [ ] No hardcoded secrets or API keys
- [ ] Sensitive values use `${ENV_VAR}` placeholders
- [ ] CORS settings appropriate for the endpoint

### Kafka Integration
- [ ] Kafka topics use environment variables
- [ ] Proper error handling for Kafka operations
- [ ] Transactional IDs unique per environment

---

## 8. Error Handling Review

### Global Exception Handler
- [ ] New exception types added to `GlobalExceptionHandler` if needed
- [ ] Appropriate HTTP status codes mapped
- [ ] Error responses follow `ErrorResponse` structure

### Logging
- [ ] Errors logged with `logger.error()` including exception message
- [ ] Stack traces logged for unexpected exceptions
- [ ] No sensitive data in error messages

---

## 9. Code Quality Checks

### General
- [ ] No unused imports
- [ ] No commented-out code (unless with TODO explanation)
- [ ] No magic numbers - use constants from `ApplicationConstants`
- [ ] Consistent code formatting

### Null Safety
- [ ] Null checks before accessing object properties
- [ ] Use `Objects.requireNonNull()` for required parameters
- [ ] Use `Optional` for potentially absent values

### Collections
- [ ] Use `List.of()`, `Map.of()`, `Set.of()` for immutable collections
- [ ] Check for empty collections before operations
- [ ] Use streams appropriately (not over-engineered)

---

## 10. Testing Review

### Unit Tests
- [ ] Service methods have corresponding test cases
- [ ] Mock dependencies using `@MockBean` or Mockito
- [ ] Test both success and failure scenarios
- [ ] Test edge cases (null, empty, boundary values)

### Integration Tests
- [ ] Controller tests use `@WebMvcTest` or `@SpringBootTest`
- [ ] Repository tests use `@DataMongoTest`

---

## 11. Documentation Review

### API Documentation
- [ ] Swagger/OpenAPI annotations if adding new endpoints
- [ ] Update `docs/` folder if significant changes

### Code Comments
- [ ] Complex business logic has explanatory comments
- [ ] Public methods have Javadoc for non-obvious behavior
- [ ] No redundant comments stating the obvious

---

## 12. Final Checklist

- [ ] Code compiles without errors: `mvn compile`
- [ ] All tests pass: `mvn test`
- [ ] No new SonarQube issues introduced
- [ ] PR description explains the change and testing done
- [ ] Related documentation updated if needed

---

## Quick Reference: Common Patterns

### Permission Constants Location
`org.enphase.events.faas.constants.ApplicationConstants.PermissionIdConstants`

### Exception Types
| Exception | HTTP Status | Use Case |
|-----------|-------------|----------|
| `ResourceNotFoundException` | 404 | Entity not found |
| `InvalidOperationException` | 400 | Business rule violation |
| `InvalidActionException` | 400 | Invalid action type |
| `CreateOperationException` | 400 | Creation failure |
| `InsufficientPermissionsException` | 403 | Authorization failure |
| `DuplicateKeyException` | 400 | Unique constraint violation |

### Catalog IDs
- Check `ApplicationConstants` for common catalog IDs
- Use `CatalogDetailService` to resolve catalog values

### Kafka Topics
- Policy rules: `kafka.producer.topic`
- External events: `kafka.externalEvents.producer.topic`
