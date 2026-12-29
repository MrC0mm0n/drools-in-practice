# Drools in Practice: Companion Codebase

Multi-module Maven codebase implementing the examples and patterns from *Drools in Practice: The Rule Engine and Spring Boot* using **Apache KIE / Drools 10.2.0**, **Kogito 10.2.0**, and **Spring Boot 3.5.10** (Java 17 baseline).

## Modules

| Module | Chapter | What it covers |
| --- | --- | --- |
| `ch02-getting-started` | Chapter 2 | Minimal loan-eligibility rules, `kmodule.xml`, stateful and stateless `KieSession`s, JUnit 5 tests |
| `ch03-drl-language` | Chapter 3 | DRL patterns, `declare`, `function`, `query`, globals, `accumulate`, `not`/`exists`/`forall`/`from`, regex, null-safe `!.`, `insertLogical` truth maintenance, `agenda-group`/`activation-group`, loop avoidance, `.dsl`/`.dslr` |
| `ch04-rule-units` | Chapter 4 | `RuleUnitData`, `DataStore`, `DataStream`, `SingletonStore`, OOPath expressions, `LoanUnit` & `AlarmUnit` |
| `ch05-decision-tables` | Chapter 5 | Excel decision table (`rates.drl.xlsx`), `SpreadsheetCompiler`, exclusive ranges + activation groups, `.drt` rule template with `ObjectDataCompiler` |
| `ch06-dmn` | Chapter 6 | DMN model (`loan-approval.dmn`), `ItemDefinition`, UNIQUE hit-policy decision table, FEEL BKM (`Monthly payment`), `DecisionService`, `DMNRuntime` |
| `ch07-cep` | Chapter 7 | Stream mode, `@Role(EVENT)` / `@Timestamp` / `@Expires`, `SessionPseudoClock`, `entry-point`, `window:time(5m)`, `window:length(10)`, missing-event temporal detection (`not ... after[0s, 10m]`) |
| `ch08-pricing-kjar` | Chapter 8 | `<packaging>kjar</packaging>` artifact compiled and validated at build time with `kie-maven-plugin` |
| `ch08-dynamic-runner` | Chapter 8 | Loading the compiled KJAR from the classpath, runtime DRL compilation with `KieFileSystem` / `KieBuilder`, compile-error checks |
| `ch09-spring-boot-plain` | Chapter 9 (A & B) | Spring Boot 3.5 service with singleton `KieContainer`/`KieBase`/`DMNRuntime` beans, per-request `KieSession` with `fireAllRules` cap, `LoanUnit` with `@ConfigurationProperties`, RFC 7807 `ProblemDetail` errors, Actuator, MockMvc ITs |
| `ch09-spring-boot-kogito` | Chapter 9 (C) | Kogito on Spring Boot 3.5 with `drools-decisions-spring-boot-starter` and `kogito-maven-plugin`, auto-generated `/Loan%20approval` REST endpoint, injected `DecisionModels` via `ScoringFacade`, strict DMN type checking |
| `ch10-performance` | Chapter 10 | `KieContainerSessionsPool`, `AgendaEventListener` observability, atomic `KieBase` hot-swap (`AtomicReference<KieBase>`) |

## Build & Test

```bash
mvn test
```

Build the KJAR and package the Spring Boot apps as well:

```bash
mvn verify
```

### Run the Spring Boot Services

Plain Drools + Rule Units + DMN service (`ch09-spring-boot-plain`):

```bash
mvn -pl ch09-spring-boot-plain spring-boot:run
```

Example request:

```bash
curl -X POST http://localhost:8080/api/loans/decisions \
  -H "Content-Type: application/json" \
  -d '{"applicant":{"name":"Ana","age":34,"creditScore":740,"debtToIncome":0.25},"amount":20000}'
```

Kogito DMN service (`ch09-spring-boot-kogito`):

```bash
mvn -pl ch09-spring-boot-kogito spring-boot:run
```

Example request:

```bash
curl -X POST http://localhost:8080/Loan%20approval \
  -H "Content-Type: application/json" \
  -d '{"Applicant":{"Age":34,"Credit score":740,"Debt to income":0.25},"Requested amount":20000}'
```

## Notes

- Prerequisites: Java 17+ (tested on OpenJDK 25 targeting `--release 17`) and Maven 3.9+.
- Every module pins Drools / Kogito to `10.2.0` and Spring Boot to `3.5.10`.
- **Drools 10.2.0 details confirmed by this build:**
  - `org.kie:kie-dmn-core` is managed by `org.kie:kie-dmn-bom:10.2.0` (not `drools-bom`).
  - `drools-engine` is executable-model only, so classic `kmodule.xml` modules run `kie-maven-plugin:10.2.0` (`<goal>build</goal>`), and runtime `KieFileSystem` builds pass `ExecutableModelProject.class` to `buildAll(...)`.
  - Standalone `drools-ruleunits-engine` requires `org.drools:drools-wiring-dynamic` for runtime class generation, and `DataStream.append(...)` events must be pushed after `createRuleUnitInstance(...)`.
  - Spreadsheet decision tables require the compound extension `.drl.xlsx` (or `.drl.xls` / `.drl.csv`) to be picked up by `kie-maven-plugin`.

