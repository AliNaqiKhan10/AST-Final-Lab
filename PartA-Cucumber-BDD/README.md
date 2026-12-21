# Part A — Cucumber BDD: Shopping Cart

Behaviour Driven Development of a `shop.Cart` system using **Java 17 + Maven + Cucumber 7 + JUnit 5**.

Course: CSE482 Automated Software Testing · Part A (Cucumber).

**Repository:** https://github.com/AliNaqiKhan10/AST-Final-Lab (folder `PartA-Cucumber-BDD/`)

---

## 1. System Under Test

`src/main/java/shop/Cart.java` — a shopping cart with these rules:

| Rule | Detail |
|------|--------|
| Catalogue | Pen $2, Notebook $5, Backpack $40, Headphones $60 |
| Max quantity | 10 of any one item |
| Adding | Quantity must be ≥ 1 (`Quantity must be at least 1`); adding an existing item increases its quantity; over 10 → `Cannot have more than 10 of an item` |
| Discounts | `SAVE10` = 10% off any subtotal; `SAVE20` = 20% off only when subtotal ≥ $100; any other code → `Invalid code` |
| Shipping | $5, free when the discounted subtotal ≥ $50 (and $0 on an empty cart) |

All money is computed in integer **cents** to avoid floating-point errors. Business logic lives only in `Cart.java`; step definitions stay thin.

## 2. Project structure

```
PartA-Cucumber-BDD/
├── pom.xml
├── src/main/java/shop/Cart.java               # SUT
├── src/test/java/runner/RunCucumberTest.java  # @Suite runner
├── src/test/java/steps/
│   ├── World.java            # shared state injected by PicoContainer (2G)
│   ├── Hooks.java            # @Before / @After / @AfterStep (2D)
│   ├── ParameterTypes.java   # custom {money} and {code} types (2C)
│   └── CartSteps.java        # Given / When / Then step definitions
├── src/test/resources/features/cart.feature   # Gherkin specification
├── src/test/resources/junit-platform.properties
├── reports/                  # committed HTML + JSON Cucumber reports (2F)
└── docs/                     # evidence logs (undefined steps, passing runs, tag runs)
```

## 3. Setup

- Java 17+ and Maven 3.9+ on the `PATH`.
- Dependencies (Cucumber, JUnit) download automatically from Maven Central on first run.

```powershell
mvn -version
```

## 4. Run commands

```powershell
mvn test
```

Runs the whole suite (**21 scenarios / 96 steps**). The runner is annotated with
`@Suite`, `@IncludeEngines("cucumber")` and `@SelectClasspathResource("features")`.

### Run by tag (Task 2E)

```powershell
mvn test -D"cucumber.filter.tags=@smoke"
```
```powershell
mvn test -D"cucumber.filter.tags=@regression"
```
```powershell
mvn test -D"cucumber.filter.tags=@negative"
```

Exclude a group:

```powershell
mvn test -D"cucumber.filter.tags=not @negative"
```

(Defaults live in `src/test/resources/junit-platform.properties`; the command line overrides them.)

## 5. Reports (Task 2F)

`cucumber.plugin` produces an **HTML** and a **JSON** report at
`target/cucumber-reports/`. A committed copy is kept in [`reports/`](reports/):

- `reports/cucumber-report.html` — open in a browser to see every scenario.
- `reports/cucumber-report.json`

## 6. How the tasks map to the code

| Task | Where |
|------|-------|
| 1A Setup / runner | `pom.xml`, `runner/RunCucumberTest.java` |
| 1B Feature, ≥6 scenarios, Given/When/Then/And/But | `features/cart.feature` |
| 1C Undefined-step snippets | `docs/task1c-undefined-steps.txt` |
| 1C Cucumber Expressions `{int}` `{string}` + 8+ reused steps | `steps/CartSteps.java` |
| 1D Implementation (logic out of steps) | `shop/Cart.java` |
| 1E 3 negative scenarios | `@negative` scenarios in `cart.feature` |
| 2A Background + Scenario Outline (7 rows) | `cart.feature` |
| 2B Data Table with `asMaps()` | `the customer adds these items:` in `CartSteps.java` |
| 2C Custom `@ParameterType` ({money}, {code}) used in 2+ steps | `steps/ParameterTypes.java` |
| 2D Hooks `@Before`/`@After`/`@AfterStep` | `steps/Hooks.java` |
| 2E Tags + filter commands | `@smoke` `@regression` `@negative` + section 4 |
| 2F HTML + JSON reports | `junit-platform.properties`, `reports/` |
| 2G Shared `World` (picocontainer) + expected errors | `World.java`, `CartSteps.java` |

## 7. Evidence (`docs/`)

- `task1c-undefined-steps.txt` — the snippets Cucumber prints before steps exist.
- `task1d-all-scenarios-pass.txt` — full run, 21/21 passing.
- `task2e-tag-run-smoke.txt` — `@smoke` run (3 scenarios).
- `task2e-tag-run-exclude-negative.txt` — `not @negative` run (17 scenarios).
- `all-test-pass.png` — screenshot of all 21 scenarios / 96 steps passing (`mvn test`).
- `smoke-tests.png` — screenshot of a tag run (`mvn test -Dcucumber.filter.tags=@smoke`): 3 scenarios run, 18 skipped.
