# Spring Boot Fix-It Drill — Rules

Companion to `SPRINGBOOT.md` (reference material) and the original coding drill in
the Blackboard-Interview repo (`drill-rules.md`/`progress.md` there — DSA/Streams
focused). This drill is Spring Boot-specific and format is deliberately different:
**you're handed working-but-broken code and a bug report, not a blank stub.** The
goal is interview-style debugging fluency, not from-scratch implementation.

State lives in `progress.md` as a JSON block: `tier`, `sentInTier` (IDs already
sent in the current tier), and `history` (list of `{date, id, topic}`).

## When asked for "the next fix-it" / "this week's Spring Boot drill"

1. Read `progress.md`.
2. Pick one problem from the current tier's pool below that is NOT in
   `sentInTier`. If the whole tier has been sent, advance
   CORE -> MVC -> DATA -> SECURITY -> TESTING -> ADVANCED (loops back to CORE
   with `sentInTier` reset after ADVANCED), and pick from the new tier.
3. Reply with ONLY a short bug report (1-3 sentences, framed like a ticket a
   teammate filed — the observed wrong behavior, not the cause), ending with a
   short sign-off. Do NOT name the underlying Spring concept/annotation at
   fault, and do NOT give a hint, approach, or fix.
4. Harness: write the actual buggy code under
   `src/main/java/com/drill/<tier>/<id>/...` (a small, realistic class or two —
   controller/service/entity/config as fits the bug) with the bug genuinely
   embedded (not commented out, not a TODO — real code that compiles but
   misbehaves per the bug report). Write a corresponding JUnit test under
   `src/test/java/com/drill/<tier>/<id>/...` that currently FAILS because of
   the bug (red test), using whichever test slice fits
   (`@SpringBootTest`/`@WebMvcTest`/`@DataJpaTest`/plain Mockito unit test —
   see `SPRINGBOOT.md` section 8 for which to pick). The user's job is to edit
   the source until `./mvnw test -Dtest=<TestClass>` passes — don't make them
   write their own test cases.
5. Append the chosen ID to `sentInTier` and to `history` (with today's date and
   a short topic label, not the annotation/pattern name) in `progress.md`, then
   commit with a message like "drill: sent C3".
6. If the user replies with a fix afterward, react with feedback only —
   whether they fixed the actual root cause or patched a symptom, whether the
   same class of bug could resurface elsewhere in the file, and (since this is
   explicitly mid/senior-track) whether their fix is the idiomatic Spring way
   to solve it vs. a workaround. Never give the full fix unless explicitly
   asked (e.g. "show me the fix", "just tell me").
7. Once a task is considered complete (test passes, no more feedback being
   iterated on), archive it: add a short comment block above the fixed code
   explaining what the bug was and why the fix works (mirrors the
   Blackboard-Interview archiving convention), and leave the now-passing test
   in place (don't delete it — unlike the other repo's Main.java pattern,
   each drill here keeps its own test file permanently, so there's no
   "overwrite Main.java" step to worry about).

## Format notes

- Every drill is a **diagnose-and-fix**, not a blank-method stub. The buggy
  code should look like something a real teammate wrote and shipped — plausible,
  not a strawman.
- Bug reports describe symptoms a user/ops person would see ("payments over
  £1000 aren't auto-approving", "the health check is public and leaking stack
  traces"), never internals ("your @Transactional is on the wrong method").
- Keep each drill scoped to ONE bug. Don't stack multiple unrelated bugs in
  the same drill.
- Where realistic, prefer bugs that only show up under a specific condition
  (e.g. only on the second call, only when a list has >1 item, only in a
  concurrent scenario) — that mirrors how these bugs actually surface in real
  interviews and real codebases, and is more instructive than an always-broken
  stub.

## CORE POOL (C1-C8) — DI, beans, config, lifecycle

- C1. Field-injected `@Autowired` service is impossible to unit test without spinning up Spring — a hand-written `new Service(...)` in a plain test throws NPE on the dependency.
- C2. Two beans implement the same interface; the app fails to start with an ambiguous-bean error.
- C3. A `@Value`-injected config field is always null/default at runtime despite being set correctly in `application.yml`.
- C4. A `@Bean` method's declared return type is a concrete class instead of the interface a consumer expects, so autowiring the interface type fails elsewhere.**
- C5. A `@ConfigurationProperties`-annotated class never binds any values — always defaults.
- C6. App fails to start with `BeanCurrentlyInCreationException` — two services depend on each other.
- C7. A `@Component` class is never picked up at runtime even though it's correctly annotated.
- C8. A `@PostConstruct` method silently fails to do its setup because it depends on a field that isn't populated yet at that lifecycle point.

## MVC/REST POOL (W1-W8)

- W1. Submitting invalid input (e.g. a negative amount) returns a raw 500 instead of a clean 400.
- W2. A query parameter that should be optional causes every request without it to fail with 400.
- W3. A field in the JSON request body always arrives as null even though the client is sending it.
- W4. A custom exception thrown deep in the service layer isn't caught by the global exception handler — client sees a generic 500.
- W5. An endpoint returns full internal entity objects, and it intermittently throws serialization errors.
- W6. A "read" endpoint has a side effect (e.g. mutates a counter) — a caching layer or prefetcher silently triggers the mutation.
- W7. Hitting an endpoint with an unexpected path variable type returns an ugly stack trace instead of a clean 400.
- W8. Client requests JSON explicitly (`Accept: application/json`) but occasionally gets a 406 or wrong content type back.

## DATA/JPA POOL (D1-D8)

- D1. An endpoint listing records is fine with a handful of rows, but ops reports it getting dramatically slower as the dataset grows, well beyond what a bigger list alone should cost.
- D2. Accessing a related entity's field on a already-fetched object occasionally throws a lazy-loading error, but only outside the original request.
- D3. Adding `@Transactional` to a method didn't fix a partial-write bug — some rows still get half-committed.
- D4. App fails to start with a "no property found" error tied to a repository interface.
- D5. Saving a new entity throws an "identifier" related persistence error.
- D6. Deleting a parent record leaves orphaned child rows behind.
- D7. After a new status value was added to an enum, old historical records started reading back with the wrong status.
- D8. Submitting a duplicate unique value (e.g. re-using an idempotency key with different data) returns a raw 500 instead of a clean conflict response.

## SECURITY POOL (S1-S6)

- S1. A supposedly-public health-check endpoint returns 401.
- S2. A security review flagged that passwords are recoverable from the database.
- S3. A legitimate POST request from the frontend/API client intermittently gets rejected before it even reaches the controller.
- S4. An admin-only method is callable by any authenticated user despite an authorization annotation being present.
- S5. Server memory usage climbs steadily under load despite the API being advertised as stateless.
- S6. A user with the admin role gets "access denied" on an admin-only endpoint.

## TESTING POOL (T1-T6)

- T1. A test mocks a dependency, but the controller under test still hits the real implementation.
- T2. The test suite for a small pure-logic class takes several seconds to run per test.
- T3. A repository test fails in CI with a real-datasource connection error, despite passing locally.
- T4. A `MockMvc` test for a POST endpoint fails with an unsupported-media-type error even though the real app works fine from a browser/Postman.
- T5. A test passes in isolation but fails when the full suite runs together.
- T6. A unit test's `@InjectMocks` object has a null dependency at runtime despite the mock being declared.

## ADVANCED/OPS POOL (A1-A6)

- A1. A custom bean meant to override Spring Boot's default never actually takes effect.
- A2. The `/actuator/health` endpoint leaks internal details (stack traces, downstream URLs) to any caller.
- A3. A custom health check never shows up in `/actuator/health`.
- A4. App fails to start with a bean ordering/dependency error that only appeared after adding a new bean.
- A5. A method annotated to run in the background still blocks the calling request.
- A6. An endpoint backed by a cache keeps returning stale data after the underlying record was updated.
