# Lynx

[![CI](https://github.com/avtaritt/lynx-test-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/avtaritt/lynx-test-framework/actions/workflows/ci.yml)
[![JitPack](https://jitpack.io/v/avtaritt/lynx-test-framework.svg)](https://jitpack.io/#avtaritt/lynx-test-framework)

**A Java BDD framework for API and web testing that keeps its tests honest.**

[Latest test report](https://avtaritt.github.io/lynx-test-framework/), updated on every push to `main`.

AI can now write, review and repair tests. A test that an AI "fixed" can turn green simply because it stopped checking the thing that was broken. Lynx is built around strong assertions, and is growing a guard that detects when a change quietly weakens them.

## Quick start

Requirements: Java 25 and Docker. Docker starts three practice apps: Restful-Booker, OWASP Juice Shop and The Internet.

```bash
docker compose up -d
./mvnw verify
```

Every run replaces the report in `allure-report/index.html` at the repo root, even when tests fail. Open that file in a browser, or serve it with:

```bash
./mvnw -pl lynx-examples frontend:npx@allure-open
```

On Windows use `.\mvnw.cmd` instead of `./mvnw`.

## Run in parallel

Set `threads` in `lynx.properties` (default 4), or override it for one run:

```bash
./mvnw verify -Dthreads=2
```

Or set the environment variable `LYNX_THREADS`. Each thread drives its own browser.

## Retries and browsers

A failed scenario is run once more before the build fails; if it then passes, it is reported as flaky. Turn this off with `-Dretries=0`.

Run the browser tests in Firefox or Edge with `-Dui.browser=firefox` or `-Dui.browser=edge`. CI runs every scenario in Chrome and the UI scenarios again in Firefox.

## Run by tags

```bash
./mvnw verify -Dtags="@smoke"
./mvnw verify -Dtags="@api and not @ui"
./mvnw verify -Dtags="not @needs-display"
```

In Windows PowerShell put the whole option in quotes, because `@` is special there:

```powershell
.\mvnw.cmd verify "-Dtags=@smoke"
```

Only matching scenarios run and are counted. Scenarios tagged `@needs-display` use the system clipboard and only run with a visible browser.

The default is `not @wip`.

## Use Lynx in your own project

**Start a new project from this repo:** click **Use this template** at the top of this page, then replace the examples with your own steps and features.

**Add Lynx to an existing Maven project:**

```xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>

<dependencies>
  <dependency>
    <groupId>com.github.avtaritt.lynx-test-framework</groupId>
    <artifactId>lynx-bdd</artifactId>
    <version>v0.1.0</version>
    <scope>test</scope>
  </dependency>
</dependencies>
```

`lynx-bdd` brings in `lynx-core`, `lynx-api` and `lynx-ui`. Use `lynx-api` or `lynx-ui` alone if you only need one of them. Copy `lynx-examples` as the starting layout: a runner, `steps/`, `stepdefinitions/`, `features/` and one `lynx.properties`.

## Project layout

| Module | Files | What it gives you |
|---|---|---|
| `lynx-core` | `LynxConfig`, `TestData`, `ScenarioContext`, `Masking`, `SecretProvider` | Settings, secrets, test data, sharing values between steps |
| `lynx-api` | `ApiClient`, `ApiResponse`, `AuthStrategy` | Every HTTP method with or without headers, query, form, file, path parameters, cookies; built-in checks such as `verifyStatus`, `verifyValue`, `verifyMatchesSchema` |
| `lynx-ui` | `BasePage`, `BrowserSession`, `Locator` | Explicit, fluent and implicit waits; six ways to type; dropdowns, frames, shadow DOM, tabs, alerts, cookies, tables; built-in checks such as `verifyText`, `verifyVisible` |
| `lynx-bdd` | `TestContext`, `LynxHooks`, `CommonSteps`, `LynxRules` | Ready-made steps for responses and pages, screenshots on failure |
| `lynx-examples` | 5 Java files | Scenarios against Restful-Booker, OWASP Juice Shop and The Internet practice site |

```
lynx-examples/src/test/
  java/.../examples/
    runner/           RunCucumberIT
    steps/            ApiSteps, UiSteps (the work: locators, calls, checks)
    stepdefinitions/  ApiStepDefinitions, UiStepDefinitions (Cucumber glue only)
  resources/
    features/         .feature files
    schemas/          JSON schemas
    lynx.properties   all settings
```

## Writing a scenario

A step definition only forwards to a step method:

```java
@When("I search the product API for {string}")
public void searchProducts(String name) {
    api.searchProducts(name);
}
```

The step method does the work with the framework:

```java
public void searchProducts(String name) {
    context.setResponse(shop.getWithQuery("/rest/products/search", Map.of("q", name)));
}

public void verifyResultsInclude(String productName) {
    context.getResponse().verifyStatus(200).verifyListContains("data.name", productName);
}
```

Action methods are named after what they do. Check methods start with `verify`.

## Settings

Everything lives in `lynx.properties`. Any value can be overridden without editing the file:

| Where | Example |
|---|---|
| Environment variable | `LYNX_UI_HEADLESS=true` |
| `.env` file in the repo root | `LYNX_BOOKER_BASEURL=http://localhost:3001` |
| Maven flag | `-Dui.headless=true` |

Secrets are read only from environment variables, `.env`, or a registered `SecretProvider`, never from property files, and are masked in every report.

## Roadmap

| Stage | Scope |
|---|---|
| 1. Foundations | Core, API, UI and BDD layers, first scenarios, Allure, CI |
| 2. Coverage and quality | Full scenario coverage, layering rules, test data, contract checks, report on GitHub Pages |
| 3. lynx-guard and self-healing | Assertion strength scoring, pull request gate, honest self-healing |
| 4. Research | Measuring how often AI-repaired tests lose their assertions |

## Author

Built by [Manas Purohit](https://www.linkedin.com/in/manas-purohit-53a083302/), SDET.

## License

[MIT](LICENSE)
