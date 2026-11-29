# Lynx Test Framework

Open-source Java BDD framework for API and web testing that keeps its tests honest.
Owner: Manas Purohit (github.com/avtaritt). Licence: MIT.

The full plan is the "Lynx Test Framework: Architecture Plan" doc. This file is the
short version every coding session must follow.

## Independence rule

Lynx must never contain code, data, names or structure taken from Thor, Boots, TCS or
any client work. Write everything fresh. If something looks like it came from a client
codebase, stop and ask.

## Stack

- Java 25 (Temurin), Maven multi-module with the Maven wrapper (`./mvnw`)
- Cucumber 8 on the JUnit Platform (`cucumber-junit-platform-engine`)
- PicoContainer for dependency injection between step classes
- Selenium 4.51+ (Selenium Manager handles drivers), RestAssured 6.3+, Jackson, AssertJ
- Allure Java 3.x (`allure-cucumber8-jvm`) for reports
- ArchUnit for layering rules, Spotless for formatting, gitleaks in CI
- Docker Compose for the demo apps: Restful-Booker (port 3001), OWASP Juice Shop (port 3000)

## Modules

| Module | Owns |
|---|---|
| `lynx-core` | `LynxConfig` (per-environment config), `SecretProvider`, `ScenarioContext`, test data loading, destructive operation guard, logging |
| `lynx-api` | `ApiClient`, auth strategies, `CachedToken`, Allure request/response logging, OpenAPI contract checks |
| `lynx-ui` | Driver factory and lifecycle, `BasePage` with explicit waits, screenshot on failure, self-healing locators (Stage 3) |
| `lynx-bdd` | Cucumber setup, shared hooks, generic reusable steps, parameter types, DI wiring |
| `lynx-examples` | Feature files, steps, page objects, service clients for the two demo apps |
| `lynx-guard` | Stage 3, standalone: assertion strength scoring, before/after diff, Maven plugin, PR gate |
| `lynx-lab` | Stage 4: AI repair experiments for the "Green but Blind" paper |

Base package: `io.github.avtaritt.lynx`.

## Layering rules (enforced by ArchUnit tests)

1. Feature file -> step definitions -> page object or service client -> framework module. Never skip a layer.
2. Step classes never import `org.openqa.selenium` or `io.restassured`.
3. All waiting goes through `BasePage` explicit waits. Implicit wait stays 0. `Thread.sleep` is banned.
4. One step class and one page/client class per feature. Class names end in `Steps`, `Page` or `Client`.
5. No hard-coded URLs, credentials or environment names. Everything comes from `LynxConfig`.
6. Locators are `private static final` fields in the page object. Prefer id or data-test, then CSS. XPath only as a last resort.

## Assertion strength rules (the heart of Lynx)

1. Assert values, not presence. `isEqualTo(150)`, never just `isNotNull()`.
2. Every Then step asserts something. Every scenario has at least one value assertion.
3. Negative scenarios also check that nothing changed (e.g. 403 AND the booking is unchanged).
4. Never catch an assertion error to continue. Soft assertions only if collected and reported together.
5. Prefer comparing whole objects (records) so a new field cannot go unchecked.

## Secrets

- No secret in the repo, in property files, or in logs. Ever.
- Secrets come through `SecretProvider`: environment variables (`LYNX_*`) and a git-ignored `.env` locally; GitHub Actions secrets in CI.
- Mask Authorization headers, token cookies and password fields as `****` in logs and Allure.
- Restful-Booker and Juice Shop demo credentials are public and may live in `lynx.properties`.

## Self-healing (Stage 3, lynx-ui)

- Heals only how an element is found, for actions (click, type). Never heals reads used in assertions.
- Every heal is reported in Allure with old locator, element used, score and a suggested fix.
- `ui.healing.mode`: `off`, `warn` (local default), `fail` (CI default).
- Fingerprints update only on clean, unhealed passes.

## BDD conventions

- One feature per capability. Describe behaviour, not clicks.
- Background for shared setup, Scenario Outline for data variations, about 7 steps max per scenario.
- Tags: `@api` `@ui` `@e2e`, `@smoke` `@regression`, `@booker` `@juiceshop`, `@destructive`, `@wip` (excluded in CI).
- `ScenarioContext` is fresh per scenario; scenarios must be able to run in parallel.

## Working agreements for coding sessions

- Plan before building. For any new module or feature, outline the classes and get approval first.
- Keep changes small and focused; show diffs for review.
- Every framework class gets unit tests; every public framework class gets a short Javadoc.
- Run `./mvnw verify` before saying something is done, and report real results.
- If the same fix fails twice, stop, explain what is happening, and ask Manas to check manually.
- No em dashes in docs or UI text.

## Environment notes

- The repo lives in a OneDrive-synced folder. If builds hit locked files in `target/`, pause OneDrive sync or move the repo outside OneDrive.
- Selenium 4.51+: `ExpectedCondition` no longer implements Guava's `Function`. Use Selenium's own types only.

## Commands

```bash
docker compose up -d                 # start demo apps
./mvnw verify                        # build + all tests
./mvnw verify -Dcucumber.filter.tags="@smoke"
./mvnw -pl lynx-examples allure:serve
```
