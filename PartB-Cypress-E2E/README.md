# Part B — Cypress End-to-End Testing

Cypress E2E test suite for **https://www.saucedemo.com** (a stable public login + shopping demo).

Course: CSE482 Automated Software Testing · Part B (Cypress).

**Repository:** https://github.com/AliNaqiKhan10/AST-Final-Lab (folder `PartB-Cypress-E2E/`)

---

## Setup & run

```powershell
npm install
```

Run everything (headless):

```powershell
npm test
```

Open the interactive runner:

```powershell
npm run open
```

Run a single file:

```powershell
npx cypress run --spec cypress/e2e/login.cy.js
```

> **Latest result: 12/12 tests passing across 4 spec files.**

## Folder structure

```
PartB-Cypress-E2E/
├── cypress.config.js          # baseUrl + settings
├── cypress/
│   ├── e2e/
│   │   ├── login.cy.js        # Task 1 - 3 login tests
│   │   ├── navigation.cy.js   # Task 1 - 2 navigation tests
│   │   ├── form.cy.js         # Task 1 - 1 form test (checkout)
│   │   └── assertions.cy.js   # Task 2 - assertions, alias, custom command, beforeEach
│   └── support/
│       ├── commands.js        # custom commands: cy.login(), cy.addFirstItemToCart()
│       └── e2e.js             # loads commands + global config
└── package.json
```

## Task 1 — UI Test Suite (6 test cases)

Every test uses `cy.visit()`, `cy.get()` and `cy.should()`.

| Test | File | What it checks |
|------|------|----------------|
| Login 1 – valid login | `login.cy.js` | lands on `/inventory.html`, title = "Products" |
| Login 2 – wrong password | `login.cy.js` | error message is shown |
| Login 3 – empty fields | `login.cy.js` | "Username is required" validation |
| Navigation 1 – open product | `navigation.cy.js` | product detail page opens (`/inventory-item.html`) |
| Navigation 2 – two pages | `navigation.cy.js` | Cart then Products, each heading correct |
| Form 1 – checkout form | `form.cy.js` | fills name/zip, finishes, "Thank you for your order!" |

## Task 2 — Assertions, Aliases & Custom Commands

In `cypress/e2e/assertions.cy.js` (+ `cypress/support/commands.js`):

- **Assertion practice** – three tests using `should('be.visible')`, `should('have.text', …)`, and `should('have.attr', …)`, each on a different element.
- **Negative assertion** – `should('not.exist')` on the error element of a successful page.
- **Alias practice** – `cy.get('.title').as('pageTitle')` then reused via `cy.get('@pageTitle')`.
- **Custom command** – `cy.login()` defined in `commands.js` and used across navigation/form/assertion specs.
- **beforeEach hook** – logs in / visits before every test so `cy.visit()` isn't repeated.
- **Bonus** – `cy.contains()` to find by text and `cy.screenshot()` to capture the page.

### Task 2 reflection — one difficulty and how I solved it

The trickiest part was that the navigation and checkout tests each need an already-authenticated session, and copy-pasting the three login steps into every test made the specs long and fragile — one selector change meant editing many places. I solved this by extracting a reusable `cy.login()` custom command in `cypress/support/commands.js` and calling it from a `beforeEach()` hook, which made every spec shorter and consistent. I also ran into intermittent failures where a harmless JavaScript error thrown by the demo site aborted my tests before the assertions ran. After reading the Cypress docs I added a `Cypress.on('uncaught:exception', () => false)` handler in `support/e2e.js`, which tells Cypress to ignore unrelated app errors, and the suite became stable.

## Screenshots

- `docs/all-tests-pass.png` — `npm test` run with all 12 tests passing (4 specs, "All specs passed!").

Run `npm test` and screenshot the passing summary table, or `npm run open` and screenshot the green runner. Failure screenshots (if any) land in `cypress/screenshots/`.
