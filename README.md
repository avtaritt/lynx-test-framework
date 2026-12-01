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
    <version>v0.3.0</version>
    <scope>test</scope>
  </dependency>
</dependencies>
```

`lynx-bdd` brings in `lynx-core`, `lynx-api` and `lynx-ui`. Use `lynx-api` or `lynx-ui` alone if you only need one of them. Copy `lynx-examples` as the starting layout: a runner, `steps/`, `stepdefinitions/`, `features/` and one `lynx.properties`.

**Use lynx-guard in another project.** lynx-guard needs nothing from the rest of Lynx, so any Java or Cucumber project can use it. It reads every `.java` file under `src/test/java/` and every `.feature` file. Add this workflow to the other project as `.github/workflows/guard.yml`:

```yaml
name: Lynx Guard
on:
  pull_request:
    types: [opened, synchronize, reopened, labeled, unlabeled]
permissions:
  contents: read
  pull-requests: write
jobs:
  guard:
    name: Assertion guard
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v5
        with:
          path: head
      - uses: actions/checkout@v5
        with:
          ref: ${{ github.event.pull_request.base.sha }}
          path: base
      - uses: actions/checkout@v5
        with:
          repository: avtaritt/lynx-test-framework
          ref: v0.3.0
          path: lynx
      - uses: actions/setup-java@v5
        with:
          distribution: temurin
          java-version: "25"
      - name: Build lynx-guard
        working-directory: lynx
        run: ./mvnw -B -ntp -q -pl lynx-guard -am package -DskipTests
      - name: Compare assertions with the target branch
        env:
          REVIEWED: ${{ contains(github.event.pull_request.labels.*.name, 'assertions-reviewed') }}
        run: |
          flag=""
          if [ "$REVIEWED" = "true" ]; then flag="--reviewed"; fi
          java -jar lynx/lynx-guard/target/lynx-guard-*-cli.jar --base base --head head \
            --markdown guard-report.md --json guard-report.json $flag
      - name: Comment on the pull request
        if: always() && hashFiles('guard-report.md') != ''
        continue-on-error: true
        uses: marocchino/sticky-pull-request-comment@v2
        with:
          header: lynx-guard
          path: guard-report.md
```

Then create the label `assertions-reviewed` in that repository and, after the first run, make **Assertion guard** a required check. The guard runs on Java 25 even if the other project uses an older Java, because it only reads the source files. To use it as a library instead, depend on `lynx-guard` from JitPack like the snippet above.

## Project layout

| Module | Files | What it gives you |
|---|---|---|
| `lynx-core` | `LynxConfig`, `TestData`, `ScenarioContext`, `Masking`, `SecretProvider` | Settings, secrets, test data, sharing values between steps |
| `lynx-api` | `ApiClient`, `ApiResponse`, `AuthStrategy` | Every HTTP method with or without headers, query, form, file, path parameters, cookies; built-in checks such as `verifyStatus`, `verifyValue`, `verifyMatchesSchema` |
| `lynx-ui` | `BasePage`, `BrowserSession`, `Locator` | Explicit, fluent and implicit waits; six ways to type; dropdowns, frames, shadow DOM, tabs, alerts, cookies, tables; built-in checks such as `verifyText`, `verifyVisible`; honest self-healing for actions |
| `lynx-bdd` | `TestContext`, `LynxHooks`, `CommonSteps`, `LynxRules` | Ready-made steps for responses and pages, screenshots on failure |
| `lynx-guard` | `LynxGuard`, `GuardScanner`, `GuardDiff` | Scores every check in Java tests and feature files and fails a pull request that removes or loosens one |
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

## lynx-guard

A test can stay green after its checks are weakened, for example when an AI tool "fixes" a failing test by loosening it. lynx-guard compares the tests in a pull request with the target branch and scores every check:

| Score | Kind | Examples |
|---|---|---|
| 4 | Whole object | `verifyBodyEquals`, `usingRecursiveComparison().isEqualTo` |
| 3 | Exact value | `isEqualTo`, `assertEquals`, `verifyStatus`, `verifyText`, most Then steps |
| 2 | Partial or shape | `contains`, `hasSize`, `isGreaterThan`, `verifyMatchesSchema` |
| 1 | Presence | `isNotNull`, `isNotEmpty`, `verifyValuePresent`, "is shown" steps |
| 0 | Cannot fail | comparing a value with itself, `assertTrue(true)`, a check inside an `if` or a swallowing `catch` |

| Change | Result |
|---|---|
| Check removed, loosened, or made unable to fail | Fail |
| Scenario loses a Then step | Fail |
| `@Disabled`, `@Ignore` or `@wip` added | Fail |
| Expected value changed | Warning |
| Check added or strengthened | Pass, listed as strengthened |

On every pull request the `Lynx Guard` workflow posts the result as a comment. If the changes are intended, a reviewer adds the label `assertions-reviewed` and the check passes.

Run it locally against a checkout of `main`:

```
.\mvnw.cmd -pl lynx-guard -am package -DskipTests
java -jar lynx-guard\target\lynx-guard-0.1.0-SNAPSHOT-cli.jar --base ..\lynx-main --head .
```

## Self-healing

When a locator stops matching, Lynx can find the element it was meant to find, but only for actions and only when it is sure.

- Every locator that works during a local run leaves a fingerprint (tag, id, name, type, label, text, classes and more) in `src/test/resources/lynx-fingerprints/<Page>.json`. Commit these files.
- When an action (click, typing, hover, right click, drag, select, upload) cannot find its element, Lynx scores every visible element with the same tag against the fingerprint. It heals only when the best match scores at least 0.7 and is at least 0.1 ahead of the next one.
- Checks never heal. `verifyText`, `getText` and the other reads fail as before, so a test can never pass by reading the wrong element.
- Every heal is printed, attached to the scenario in the Allure report as "Self-healed locators", and listed at the end of the run with the locator to put in the code.

| `ui.healing.mode` | Behaviour |
|---|---|
| `warn` (default on your machine) | Heals, carries on, reports the heal |
| `fail` (default in CI) | Stops the test and names the suggested locator |
| `off` | No fingerprints, no healing |

CI never writes fingerprints. The scenario "A renamed field is healed and the heal is reported" renames the login field on the practice site and checks that the heal is reported.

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
