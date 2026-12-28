# University Library Management System — Spring Boot + Vue

[![CI](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java 17](https://img.shields.io/badge/Java-17-orange?logo=openjdk)](https://openjdk.org/)
[![Vue 3](https://img.shields.io/badge/Vue-3-42b883?logo=vue.js&logoColor=white)](https://vuejs.org/)
[![GitHub stars](https://img.shields.io/github/stars/qiaoxun08/library-management-system?style=for-the-badge&logo=github&label=Star)](https://github.com/qiaoxun08/library-management-system/stargazers)

> **A full-stack university library system for borrowing, seats, reviews, RBAC, audit, and operations.**

![University Library Management System hero](assets/hero-device-showcase.jpg)

[Quick start](#2-minute-quick-start) · [Interfaces](#core-interface-tour) · [Architecture](#architecture) · [中文](README.md)

## Core experience

<p align="center">
  <img src="assets/demo-reader.gif" alt="Reader workflow demo" width="49%">
  <img src="assets/demo-admin.gif" alt="Administrator workflow demo" width="49%">
</p>

The demos are recorded from the locally running Vue 3 interface with synthetic data.

## Why this is not ordinary CRUD

| Typical course project | This project |
|---|---|
| Independent screens | Reader, librarian, and administrator collaborate on one business flow |
| Scattered status checks | State transitions, inventory, reservations, and check-ins have explicit rules |
| `ROLE_ADMIN` as the permission model | Resource, action, scope, ownership, and audit concerns are separated |
| Starts locally | Docker, Flyway, health checks, recovery, tests, and CI are all present |
| Fake screenshots | Real UI captures, responsive views, and repeatable local demo initialization |

### Engineering depth

- Flyway V1-V8 with integrity constraints and active-record guards.
- Conditional state updates and `409` conflict responses for concurrent mutations.
- Role permissions plus request ID, outcome, target ID, and error audit records.
- Backup, pre-restore snapshots, readiness checks, performance smoke, and validation scripts.
- Responsive Vue workspaces with Light/Dark, 320px mobile support, focus visibility, and reduced motion.

## Core interface tour

### Reader

![Reader workspace](assets/screenshots/reader-dashboard.jpg)

Search, borrow, renew, return, reserve seats, check in, review, and follow up on due dates.

### Librarian

![Librarian workspace](assets/screenshots/librarian-dashboard.jpg)

Borrow/return queue, approvals, overdue follow-up, fines, exceptions, and audit in one workspace.

### Administrator

![Administrator workspace](assets/screenshots/admin-dashboard.jpg)

Trends, seat utilization, risk, inventory, accounts, rules, blacklist, logs, and exports.

<details>
<summary>Mobile and entry screens</summary>

<p align="center">
  <img src="assets/screenshots/reader-mobile.jpg" alt="Reader mobile workspace" width="32%">
</p>

[Administrator login](assets/screenshots/admin-login.jpg) · [Reader login](assets/screenshots/reader-login.jpg)
</details>

## Architecture

```mermaid
flowchart LR
    U[Reader / Librarian / Administrator] --> V[Vue 3 + Element Plus]
    V --> N[Nginx]
    N --> A[Spring Boot API]
    A --> D[Domain Rules]
    D --> M[MyBatis]
    M --> DB[(MySQL 8)]
    A --> R[(Redis)]
    A --> F[Flyway]
    A --> L[RBAC + Audit]
    C[Docker Compose] --> V
    C --> A
    C --> DB
    C --> R
```

## 2-minute quick start

```bash
git clone https://github.com/qiaoxun08/library-management-system.git
cd library-management-system
./scripts/setup-demo-env.sh
docker compose up -d
```

`setup-demo-env.sh` creates only a local `.env`, generates random demo credentials, and prints the three login accounts. No real password is stored in the repository.

<details>
<summary>Production environment</summary>

Copy `.env.example` and configure `DB_PASSWORD`, `REDIS_PASSWORD`, `JWT_SECRET`, `AES_SECRET_KEY`, and the first administrator values. Keep `DEMO_MODE=false` in production.
</details>

<details>
<summary>Repository map</summary>

```text
library-system/src/main/java/com/library/        # controllers, services, domain rules, mappers
library-system/src/main/resources/db/migration/  # Flyway migrations
vue-frontend/src/views/                         # role workspaces
assets/                                         # real screenshots and demo GIFs
scripts/                                        # validation, demo, backup, recovery
docs/                                           # API, RBAC, architecture, security
```
</details>

<details>
<summary>Documentation and validation</summary>

- [API contract baseline](docs/API_CONTRACT.md)
- [RBAC matrix](docs/RBAC_MATRIX.md)
- [Architecture](ARCHITECTURE.md)
- [Dependency scan](docs/DEPENDENCY_SCAN.md)
- [Contributing](CONTRIBUTING.md)
- [Security policy](SECURITY.md)

```bash
./scripts/validate.sh
```
</details>

## Data boundaries

The demo UI uses synthetic data. This repository does not include real schools, readers, borrowing records, passwords, database addresses, or unredacted screenshots.

## License

[MIT](LICENSE)
