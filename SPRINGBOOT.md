# Spring Boot Reference

A working reference for Spring Boot interview readiness — core concepts, annotations,
imports, and the gotchas interviewers actually probe for. Companion to the fix-it
drills in `drill-rules.md`.

---

## 1. The Core Idea: IoC and DI

Spring's whole value proposition is **Inversion of Control (IoC)**: instead of your
code creating its own dependencies (`new PaymentService(new PaymentRepository())`),
you declare what you need and a container builds and hands them to you. That
container is the **ApplicationContext**.

**Dependency Injection (DI)** is the mechanism IoC uses to do this. Three ways to
inject:

```java
// Constructor injection (preferred)
@Service
public class PaymentService {
    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) { // no @Autowired needed
        this.repository = repository;                     // if there's only one constructor
    }
}

// Field injection (works, but avoid it)
@Service
public class PaymentService {
    @Autowired
    private PaymentRepository repository;
}

// Setter injection (rare, used for optional dependencies)
@Service
public class PaymentService {
    private PaymentRepository repository;

    @Autowired
    public void setRepository(PaymentRepository repository) {
        this.repository = repository;
    }
}
```

**Why constructor injection is preferred (a real interview question):**
1. `final` fields — the dependency can't be reassigned after construction, and the
   compiler forces you to provide it.
2. Testability — you can `new PaymentService(mockRepository)` directly in a unit
   test without needing Spring or reflection tricks.
3. No hidden nulls — if a required dependency is missing, the app fails to start
   (fail fast) instead of throwing `NullPointerException` later at runtime.
4. Makes circular dependencies visible at compile/startup time instead of Spring
   silently working around them.

---

## 2. Stereotype Annotations

All of these are specializations of `@Component` — they mark a class as a Spring
bean to be picked up by component scanning. The different names exist for
*readability and tooling*, not different technical behavior (with one exception:
`@Repository` also enables exception translation, see below).

| Annotation        | Layer                  | Notes                                                                                                                             |
|-------------------|------------------------|-----------------------------------------------------------------------------------------------------------------------------------|
| `@Component`      | generic                | base annotation, use when nothing more specific fits                                                                              |
| `@Service`        | business/service logic | purely semantic — no extra behavior over `@Component`                                                                             |
| `@Repository`     | data access            | translates JPA/JDBC exceptions into Spring's unchecked `DataAccessException` hierarchy                                            |
| `@Controller`     | web (returns views)    | used with view resolvers (Thymeleaf, JSP)                                                                                         |
| `@RestController` | web (returns data)     | `@Controller` + `@ResponseBody` combined — every method's return value is serialized straight to the response body (usually JSON) |

```java
@RestController
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }
}
```

**Component scanning**: `@SpringBootApplication` (on your main class) implicitly
scans the package it's in and all sub-packages for these annotations. If a bean
lives outside that package tree, it won't be found unless you add
`@ComponentScan(basePackages = "...")`.

---

## 3. Configuration & Beans

Not everything is a class you own (you can't put `@Component` on a third-party
library class). For those, declare beans manually in a `@Configuration` class:

```java
@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    @Primary // used when multiple beans of the same type exist and one isn't @Qualifier'd
    public Clock systemClock() {
        return Clock.systemUTC();
    }
}
```

**Resolving ambiguity when multiple beans of the same type exist:**
```java
@Service
public class ReportService {
    public ReportService(@Qualifier("systemClock") Clock clock) { ... }
}
```

**Reading config values** from `application.yml`/`application.properties`:
```java
@Value("${payments.max-auto-approve-amount}")
private BigDecimal maxAutoApprove;
```
For anything more than a couple of values, prefer a typed properties class instead
of scattering `@Value`:
```java
@ConfigurationProperties(prefix = "payments")
public record PaymentProperties(BigDecimal maxAutoApproveAmount, String defaultCurrency) {}
```
(needs `@EnableConfigurationProperties(PaymentProperties.class)` or
`@ConfigurationPropertiesScan` on the application class)

**Profiles** — different config per environment:
```yaml
# application.yml
spring:
  config:
    activate:
      on-profile: test
```
```java
@Profile("test")
@Bean
public PaymentGateway fakePaymentGateway() { return new FakePaymentGateway(); }
```
Activate with `-Dspring.profiles.active=test` or `SPRING_PROFILES_ACTIVE=test`.

**Bean lifecycle callbacks:**
```java
@PostConstruct // runs once, right after dependency injection completes
void init() { ... }

@PreDestroy // runs once, during graceful shutdown
void cleanup() { ... }
```

**Bean scopes** (default is `singleton` — one shared instance for the whole
ApplicationContext):
```java
@Component
@Scope("prototype") // a new instance every time it's injected/requested
public class ReportBuilder { ... }
```

---

## 4. Spring MVC / REST

```java
@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService service;
    public PaymentController(PaymentService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> get(@PathVariable UUID id) {
        return service.find(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<PaymentResponse> list(@RequestParam(required = false) String status) {
        return service.list(status);
    }
}
```

| Annotation                                                                          | Purpose                                                                                                                                                                 |
|-------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `@RequestMapping("/payments")`                                                      | base path for all methods in the controller (class-level), or maps a method (method-level, older style — `@GetMapping` etc. are shorthand for this + a fixed HTTP verb) |
| `@GetMapping` / `@PostMapping` / `@PutMapping` / `@PatchMapping` / `@DeleteMapping` | verb-specific shorthand for `@RequestMapping(method = ...)`                                                                                                             |
| `@PathVariable`                                                                     | binds a `{placeholder}` from the URL path                                                                                                                               |
| `@RequestParam`                                                                     | binds a query-string parameter (`?status=SETTLED`)                                                                                                                      |
| `@RequestBody`                                                                      | deserializes the JSON request body into a Java object (via Jackson)                                                                                                     |
| `@Valid`                                                                            | triggers Bean Validation (`jakarta.validation`) annotations on the bound object (`@NotNull`, `@Positive`, etc.)                                                         |
| `ResponseEntity<T>`                                                                 | lets you control status code + headers + body explicitly, instead of always returning 200                                                                               |

**Centralized exception handling** — instead of try/catch in every controller
method:
```java
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(PaymentNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class) // thrown by @Valid failures
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse("validation failed"));
    }
}
```

---

## 5. Spring Data JPA

```java
@Entity
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String idempotencyKey;

    @Enumerated(EnumType.STRING) // store enum as readable text, not ordinal int
    private PaymentStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;
    // getters/setters or use Lombok's @Getter/@Setter, or a Java record for immutable DTOs (not entities — JPA entities need a no-arg constructor and mutability)
}
```

```java
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByIdempotencyKey(String key);       // derived query — Spring writes the SQL from the method name
    List<Payment> findByStatusOrderByCreatedAtDesc(PaymentStatus status);

    @Query("SELECT p FROM Payment p WHERE p.amount > :threshold")
    List<Payment> findLargePayments(@Param("threshold") BigDecimal threshold);
}
```

`JpaRepository<Payment, UUID>` already gives you `save()`, `findById()`,
`findAll()`, `deleteById()`, `count()` etc. for free — no implementation needed,
Spring generates one at startup.

**`@Transactional`** — wraps a method in a database transaction, commits on
success, rolls back on unchecked exception:
```java
@Service
public class PaymentService {
    @Transactional
    public Payment approve(UUID id) {
        Payment payment = repository.findById(id).orElseThrow();
        payment.setStatus(PaymentStatus.APPROVED);
        return repository.save(payment); // not even strictly needed inside a
                                          // @Transactional method on a managed
                                          // entity — dirty checking flushes
                                          // changes automatically
    }
}
```

**Classic gotcha — self-invocation breaks `@Transactional`:**
`@Transactional` (and `@Async`, `@Cacheable`) work via a proxy Spring wraps
around your bean. If a method on the *same class* calls another `@Transactional`
method directly (`this.otherMethod()`), it bypasses the proxy entirely, so the
transaction annotation is silently ignored. Fix: move the call through another
bean, or use `AopContext.currentProxy()` (rarely worth it — prefer restructuring).

**N+1 query problem**: fetching a list of entities, then lazily accessing a
`@ManyToOne`/`@OneToMany` field on each one in a loop triggers one extra query
*per row* instead of one join. Fixes: `@EntityGraph`, a `JOIN FETCH` in a custom
`@Query`, or batch fetching.

---

## 6. Spring Security (basics)

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // commonly disabled for stateless REST APIs; keep enabled for session/cookie-based browser apps
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/health", "/public/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // never store plaintext passwords
    }
}
```

Method-level authorization (needs `@EnableMethodSecurity`):
```java
@PreAuthorize("hasRole('ADMIN')")
public void deleteAccount(UUID id) { ... }
```

For a stateless REST API, authentication is typically JWT-based: a filter reads
the `Authorization: Bearer <token>` header, validates the token, and populates
`SecurityContextHolder` — no server-side session state, which is why
`SessionCreationPolicy.STATELESS` pairs with it.

---

## 7. Actuator

Adds operational endpoints for free once `spring-boot-starter-actuator` is on
the classpath:
- `/actuator/health` — up/down status, aggregates custom `HealthIndicator`s
- `/actuator/info` — arbitrary build/app metadata
- `/actuator/metrics` — JVM, HTTP, datasource metrics

```java
@Component
public class DownstreamHealthIndicator implements HealthIndicator {
    @Override
    public Health health() {
        boolean reachable = pingDownstreamService();
        return reachable ? Health.up().build()
                          : Health.down().withDetail("reason", "timeout").build();
    }
}
```
Most endpoints beyond `/health` and `/info` are disabled by default in
production profiles — enable explicitly via
`management.endpoints.web.exposure.include=health,info,metrics`.

---

## 8. Testing

| Annotation                                  | Loads                            | Use for                                                                |
|---------------------------------------------|----------------------------------|------------------------------------------------------------------------|
| `@SpringBootTest`                           | full ApplicationContext          | true integration tests, end-to-end through real (or embedded H2) beans |
| `@WebMvcTest(PaymentController.class)`      | just the web layer               | controller tests — mock the service layer with `@MockBean`             |
| `@DataJpaTest`                              | just the JPA layer + embedded DB | repository tests                                                       |
| plain JUnit + Mockito, no Spring annotation | nothing                          | true unit tests — fastest, no container startup                        |

```java
@SpringBootTest
@AutoConfigureMockMvc
class PaymentIntegrationTest {

    @Autowired MockMvc mockMvc;

    @Test
    void createPayment_returns201() throws Exception {
        mockMvc.perform(post("/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"idempotencyKey":"key-1","accountId":"ACC001",
                         "recipientAccountId":"ACC002","amount":100}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }
}
```

```java
@ExtendWith(MockitoExtension.class) // pure unit test, no Spring context at all
class PaymentServiceTest {

    @Mock PaymentRepository repository;
    @InjectMocks PaymentService service; // Mockito injects the @Mock fields into this via reflection

    @Test
    void rejectsNegativeAmount() {
        assertThrows(ValidationException.class, () -> service.validate(BigDecimal.valueOf(-5)));
    }
}
```

`@MockBean` (used inside `@WebMvcTest`/`@SpringBootTest`) replaces a real bean
in the Spring context with a Mockito mock — different from plain `@Mock`, which
only exists in a standalone Mockito test with no Spring context involved.

---

## 9. Auto-Configuration Mechanics

`@SpringBootApplication` is three annotations bundled together:
```java
@SpringBootConfiguration   // == @Configuration
@ComponentScan             // scans the current package + sub-packages
@EnableAutoConfiguration   // the "magic" part
public @interface SpringBootApplication { ... }
```

`@EnableAutoConfiguration` triggers Spring Boot to scan
`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
(bundled inside each `spring-boot-starter-*` jar) for candidate `@Configuration`
classes, then conditionally applies them based on what's actually on the
classpath and already defined:

```java
@Configuration
@ConditionalOnClass(DataSource.class)          // only applies if a DataSource class exists on the classpath
@ConditionalOnMissingBean(DataSource.class)     // only applies if you haven't already defined your own DataSource bean
public class DataSourceAutoConfiguration { ... }
```

This is *why* adding `spring-boot-starter-data-jpa` to your `pom.xml` is enough
to get a working `DataSource`, `EntityManagerFactory`, and transaction manager
with zero manual config — and why defining your own `@Bean` of the same type
silently takes priority and disables the auto-configured one.

---

## 10. Common Interview Gotchas (quick list)

- **Field injection with `@Autowired`** — works, but can't be made `final`, can't
  be unit-tested without Spring or reflection, and hides circular dependencies.
- **`@Transactional` self-invocation** — calling a `@Transactional` method from
  another method in the *same* class bypasses the proxy; the annotation is
  silently ignored.
- **N+1 queries** — lazy-loading an association inside a loop over a list of
  entities.
- **Constructor injection with a circular dependency** — fails fast at startup
  (good). Field injection can mask a circular dependency and sometimes "works"
  via a proxy — usually a sign the design needs rethinking, not a bug to route
  around.
- **`@Component`-scanned bean not found** — usually means it lives outside the
  package tree rooted at the `@SpringBootApplication` class.
- **Returning JPA entities directly from a `@RestController`** — leaks internal
  DB structure into the API contract and can trigger lazy-loading exceptions
  during JSON serialization outside a transaction. Use DTOs.
- **Storing passwords in plaintext, or hand-rolled hashing** — always
  `PasswordEncoder` (`BCryptPasswordEncoder`).
- **Overusing `@Value`** for many related properties instead of a typed
  `@ConfigurationProperties` class.

---

## 11. Quick Import Reference

| Import                                                                     | What it's for                                                                                             |
|----------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------|
| `org.springframework.stereotype.*`                                         | `@Component`, `@Service`, `@Repository`                                                                   |
| `org.springframework.web.bind.annotation.*`                                | `@RestController`, `@RequestMapping`, `@GetMapping`, `@RequestBody`, etc.                                 |
| `org.springframework.beans.factory.annotation.*`                           | `@Autowired`, `@Value`, `@Qualifier`                                                                      |
| `org.springframework.context.annotation.*`                                 | `@Configuration`, `@Bean`, `@Profile`, `@ComponentScan`                                                   |
| `org.springframework.boot.context.properties.*`                            | `@ConfigurationProperties`                                                                                |
| `jakarta.persistence.*`                                                    | `@Entity`, `@Id`, `@GeneratedValue`, `@Column`, `@ManyToOne`, etc. (JPA spec itself, not Spring-specific) |
| `org.springframework.data.jpa.repository.*`                                | `JpaRepository`, `@Query`                                                                                 |
| `org.springframework.transaction.annotation.Transactional`                 | `@Transactional`                                                                                          |
| `jakarta.validation.constraints.*`                                         | `@NotNull`, `@Positive`, `@Size`, etc. (Bean Validation spec)                                             |
| `org.springframework.security.config.annotation.web.builders.HttpSecurity` | security filter chain config                                                                              |
| `org.springframework.boot.test.context.SpringBootTest`                     | integration test bootstrap                                                                                |
| `org.springframework.boot.test.mock.mockito.MockBean`                      | mock a bean inside a Spring test context                                                                  |
| `org.springframework.test.web.servlet.MockMvc`                             | simulate HTTP requests without a real server                                                              |
