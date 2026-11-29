# Lynx

**A Java BDD framework for API and web testing that keeps its tests honest.**

AI can now write, review and repair tests. A test that an AI "fixed" can turn green simply because it stopped checking the thing that was broken. Lynx is a test automation framework built around strong assertions, and it is growing a guard that detects when a change quietly weakens them.

> **Status:** early development. Stage 1 (project skeleton and CI) is in place. See the roadmap below.

## What Lynx will offer

- **BDD with Cucumber 8:** business-readable scenarios on the JUnit Platform, with parallel runs and tag filtering
- **API testing** on RestAssured through one `ApiClient`: base URLs, auth, token caching and reporting handled once
- **UI testing** on Selenium 4 with explicit waits only, a fresh browser per scenario and screenshots on failure
- **Configuration per environment**, with secrets read from environment variables or a vault, never from the repo
- **Allure reports** with steps, request logs and screenshots
- **Honest self-healing:** a renamed button can be found again, but every heal is reported with a suggested fix, and checks never heal
- **lynx-guard:** scores assertion strength and fails a pull request that weakens tests

## Modules

| Module | Purpose |
|---|---|
| `lynx-core` | Configuration, secrets, scenario context, test data, safety guards |
| `lynx-api` | API client, auth strategies, token cache |
| `lynx-ui` | WebDriver lifecycle, page object base class, self-healing locators |
| `lynx-bdd` | Cucumber setup, shared hooks, reusable steps |
| `lynx-examples` | Scenarios against Restful-Booker and OWASP Juice Shop |

## Quick start

Requirements: Java 25, Docker.

```bash
# Start the demo apps
docker compose up -d

# Build and run everything
./mvnw verify          # Windows: .\mvnw.cmd verify
```

## Roadmap

| Stage | Scope |
|---|---|
| 1. Foundations | Project skeleton, CI, core, API, UI and BDD modules |
| 2. Coverage and quality | Full scenario coverage for both demo apps, layering rules, test data, contract checks |
| 3. lynx-guard and self-healing | Assertion strength scoring, pull request gate, honest self-healing |
| 4. Research | Experiments measuring how often AI-repaired tests lose their assertions |

## Design principles

1. Assert values, not presence.
2. Negative tests check that nothing changed, not just the error code.
3. Each layer has one job: scenarios describe behaviour, steps translate, page objects and clients know the app, and only the framework touches Selenium and RestAssured.
4. No secret ever lives in the repo.

## Author

Built by [Manas Purohit](https://www.linkedin.com/in/manas-purohit-53a083302/), SDET.

## License

[MIT](LICENSE)
