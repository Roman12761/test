# Code Review Guidelines — Java 25 / Spring Boot 4

## General Principles

- Follow SOLID principles and clean code practices
- Prefer composition over inheritance
- Keep methods short and focused (single responsibility)
- Use meaningful, descriptive names for classes, methods, and variables
- Avoid premature optimization — favor readability first

## Java 25 Best Practices

### Language Features
- Use **records** for immutable data carriers instead of POJOs with boilerplate
- Use **sealed classes** to model restricted type hierarchies
- Use **pattern matching** in `instanceof` and `switch` (including primitive types via JEP 507) — avoid manual casting
- Use **flexible constructor bodies** (JEP 513) where it simplifies initialization logic
- Prefer **compact source files** for simple entry points and utilities
- Use **module import declarations** (JEP 511) to keep imports clean in modular projects

### Concurrency
- Prefer **Scoped Values** (JEP 506) over `ThreadLocal` for passing contextual data in virtual thread workloads
- Use **Structured Concurrency** (JEP 505) for managing concurrent subtasks — avoid manual `ExecutorService` orchestration
- Use **virtual threads** (`Thread.ofVirtual()`) for I/O-bound tasks — do not pool virtual threads

### Performance & Runtime
- Leverage **Compact Object Headers** (JEP 519) — avoid assumptions about object memory layout
- Enable **AOT method profiling** (JEP 515) in performance-critical deployments
- Use **Stable Values** (JEP 502) for lazily-computed constants instead of double-checked locking

### API Usage
- Use `java.util.HexFormat` for hex encoding/decoding
- Use **Key Derivation Function API** (JEP 510) for cryptographic key derivation — do not roll custom implementations
- Prefer `Stream.toList()` over `Collectors.toList()`

## Spring Boot 4 Best Practices

### Architecture
- Use **constructor injection** exclusively — field injection (`@Autowired` on fields) is discouraged
- Use `@RestController` + `@RequestMapping` for REST APIs — return `ResponseEntity<>` for explicit status control
- Define beans via `@Configuration` classes or the new **BeanRegistrar** model — avoid XML configuration
- Use **Spring Modulith** for enforcing module boundaries in monolithic applications

### Declarative HTTP Clients
- Use the new **declarative HTTP interface clients** (`@HttpExchange`) instead of RestTemplate or WebClient for service-to-service calls
- Define client interfaces and let Spring generate the implementation

### API Versioning
- Use Spring Boot 4's built-in **API versioning** support — avoid custom header/path-based versioning hacks

### Null Safety
- Respect Spring Framework 7's **JSpecify-based null safety** annotations
- Mark nullable parameters and return types explicitly — treat unannotated types as non-null
- Fix all null-safety warnings before merging

### Configuration & Properties
- Use `application.yml` with type-safe `@ConfigurationProperties` — avoid scattered `@Value` annotations
- Validate configuration with `@Validated` and Jakarta Bean Validation constraints
- Never hardcode secrets — use environment variables or a secrets manager

### Data Access
- Use **Spring Data JPA** repositories with query derivation — avoid raw SQL unless necessary for performance
- Use `@Transactional(readOnly = true)` on read-only service methods
- Paginate large result sets — never return unbounded collections from the database
- Use **Flyway** or **Liquibase** for schema migrations — never modify schemas manually

### Security
- Use **Spring Security 7** with the Lambda DSL for `SecurityFilterChain` configuration
- Never disable CSRF for session-based endpoints
- Use `@PreAuthorize` / `@Secured` for method-level authorization
- Hash passwords with `BCryptPasswordEncoder` or `Argon2PasswordEncoder`
- Validate and sanitize all user inputs — never trust request data

### Error Handling
- Use `@ControllerAdvice` with `@ExceptionHandler` for centralized error handling
- Return consistent error response DTOs (status, message, timestamp, path)
- Use **ProblemDetail** (RFC 9457) for REST API error responses — Spring Boot 4 supports this natively
- Never expose stack traces or internal details in production error responses

### Observability
- Use **Micrometer** and Spring Boot Actuator for metrics
- Use **structured logging** (JSON format) for production — include correlation/trace IDs
- Configure health checks via Actuator (`/actuator/health`) with custom health indicators as needed
- Leverage **JFR integration** (JEP 518, 520) for production profiling

### Testing
- Write unit tests for service/business logic — use `@MockitoExtension` (JUnit 5/6)
- Write integration tests with `@SpringBootTest` and `@Testcontainers` for database-dependent tests
- Use `MockMvc` or `WebTestClient` for controller tests
- Test slices: `@WebMvcTest`, `@DataJpaTest`, `@JsonTest` — avoid loading the full context unnecessarily
- Aim for meaningful coverage — test edge cases and error paths, not just happy paths

### Performance
- Use **GraalVM native images** for serverless/fast-startup deployments
- Enable response compression (`server.compression.enabled=true`)
- Use caching (`@Cacheable`) with appropriate eviction policies
- Profile with JFR and Micrometer before optimizing — measure first

## Review Checklist

When reviewing a PR, verify:

- [ ] Code compiles and all tests pass
- [ ] No new compiler warnings or null-safety violations
- [ ] New public APIs have Javadoc
- [ ] REST endpoints have proper input validation
- [ ] Database queries are optimized (no N+1, proper indexing)
- [ ] Secrets and credentials are not hardcoded
- [ ] Error handling is consistent and does not leak internals
- [ ] Logging is meaningful (not excessive, not missing)
- [ ] Thread safety is considered for shared mutable state
- [ ] Breaking changes are documented
