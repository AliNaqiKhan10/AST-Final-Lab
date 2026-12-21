# CSE482 — Automated Software Testing · Final Lab Project

> ## 🔗 GitHub Repository
> ### **https://github.com/AliNaqiKhan10/AST-Final-Lab**
>
> All three parts (A, B, C) live in this single repository.

| Part | Topic | Local folder |
|------|-------|--------------|
| **A** | Cucumber BDD (Java 17 + Maven + Cucumber 7 + JUnit 5) — Shopping Cart | [`PartA-Cucumber-BDD/`](PartA-Cucumber-BDD/) |
| **B** | Cypress End-to-End testing — saucedemo.com | [`PartB-Cypress-E2E/`](PartB-Cypress-E2E/) |
| **C** | DVWA SQL Injection at High security (local lab) | [`PartC-DVWA-SQLi/`](PartC-DVWA-SQLi/) |

Each folder has its own `README.md` with the results and run commands.

## Verified results

- **Part A:** `mvn test` → **21/21 scenarios (96 steps) pass**; HTML/JSON reports in `reports/`.
- **Part B:** `npm test` → **12/12 tests pass** across 4 spec files.
- **Part C:** local DVWA fully compromised at High security — complete query log, hash dump, cracked passwords and all six answers in the Part C README.

## Quick-start for the demo video

**Part A**
```powershell
cd PartA-Cucumber-BDD
mvn test
```

**Part B**
```powershell
cd PartB-Cypress-E2E
npm install
npm run open
```

**Part C** — start Apache + MySQL in the XAMPP Control Panel, then open
`http://127.0.0.1/DVWA` (admin / password → Security: High → SQL Injection) and
follow the payloads in `PartC-DVWA-SQLi/README.md`.
