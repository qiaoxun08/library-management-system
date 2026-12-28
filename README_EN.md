# Library Management System — Spring Boot + Vue

[![CI](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)](https://openjdk.org/)
[![Vue](https://img.shields.io/badge/Vue-3-42b883?logo=vue.js&logoColor=white)](https://vuejs.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ed?logo=docker&logoColor=white)](docker-compose.yml)
[![GitHub stars](https://img.shields.io/github/stars/qiaoxun08/library-management-system?style=for-the-badge&logo=github&label=Star)](https://github.com/qiaoxun08/library-management-system/stargazers)

> **A full-stack university library product for books, borrowing, reservations, seats, reviews, and operational auditability.**

This repository organizes the system around three real workflows: **reader**, **librarian**, and **administrator**. It combines a Spring Boot service layer with a Vue 3 role-based workspace instead of presenting disconnected CRUD screens.

![Three real library workspaces](assets/readme-cover.jpg)

[Quick start](#quick-start) · [Role workflows](#role-workflows) · [Documentation](#documentation)

**If this project saves you time, please consider starring the repository: [Star this repository →](https://github.com/qiaoxun08/library-management-system/stargazers)**

### Clone in 60 seconds

```bash
git clone https://github.com/qiaoxun08/library-management-system.git
cd library-management-system
cp .env.example .env
docker compose up -d
```

![Tests](https://img.shields.io/badge/tests-117%20passed-success?style=flat-square)
![Migrations](https://img.shields.io/badge/Flyway-8%20migrations-blue?style=flat-square)
![Workspaces](https://img.shields.io/badge/workspaces-3%20roles-orange?style=flat-square)
![Production audit](https://img.shields.io/badge/npm%20production%20audit-passed-success?style=flat-square)

## Why clone it

- Clear role workflows, real UI screenshots, and a fast local start.
- Production-shaped foundations: Flyway, RBAC, audit, health checks, backups, and CI.
- Synthetic demo data only; no real school, reader, borrowing, or private configuration data.
- Clean boundaries for continued full-stack development.

## Who it is for

| Use case | Why it fits |
|---|---|
| Coursework / capstone projects | Complete frontend, backend, database, permissions, tests, and deployment |
| University library prototypes | Borrowing, seats, reservations, fines, notices, and audit workflows |
| Full-stack learning | Read the implementation through three concrete role flows |
| Extending a real product | Add mobile, open APIs, recommendations, smart seats, or analytics |

## Understand it in 3 minutes

1. Review the real interface previews above.
2. Run `docker compose up -d` and verify the local startup path.
3. Read the [API contract baseline](docs/API_CONTRACT.md).
4. Explore `library-system/src/main/java/com/library/domain` for state rules and constraints.

## Real UI previews

These screenshots come from the locally running Vue 3 interface and show the real component system, navigation, and responsive layout. The data is synthetic demo data.

<p align="center">
  <img src="assets/screenshots/reader-dashboard.jpg" alt="Reader workspace" width="49%">
  <img src="assets/screenshots/librarian-dashboard.jpg" alt="Librarian workspace" width="49%">
</p>

<p align="center">
  <img src="assets/screenshots/admin-dashboard.jpg" alt="Administrator workspace" width="49%">
  <img src="assets/screenshots/reader-mobile.jpg" alt="Reader mobile workspace" width="32%">
</p>

Entry screens: [administrator login](assets/screenshots/admin-login.jpg) · [reader login](assets/screenshots/reader-login.jpg)

## Three workspaces

![Reader, librarian and administrator workspaces](assets/role-workspaces.svg)

| Entry | What you see first | Best for |
|---|---|---|
| Reader workspace | Due dates, reservations, seats, fines, notices | Daily borrowing and study |
| Librarian workspace | Borrow/return queue, approvals, overdue follow-up | Desk and circulation work |
| Administrator workspace | Risk, inventory, accounts, rules, audit | Library operations and governance |

## What is included

- Borrowing, renewal, return, fines, book reservations, seat reservations, check-in/check-out, reviews, notifications, blacklist, and audit logs.
- Role-specific workspaces for readers, librarians, and administrators.
- Flyway migrations, RBAC, JWT, request correlation, health/readiness endpoints, conditional state updates, and database integrity constraints.
- Docker Compose deployment, backup/recovery scripts, production dependency auditing, and CI checks.

## Role workflows

![Reader, librarian and administrator workflow](assets/library-flow.svg)

| Role | Primary work | Workspace focus |
|---|---|---|
| Reader | Discover, borrow, reserve, review | Due dates, pending reservations, seat check-in, fines, notifications |
| Librarian | Operate and resolve exceptions | Borrow/return queue, approvals, overdue follow-up, fines |
| Administrator | Govern and understand operations | Trends, utilization, risk, inventory, accounts, audit |

## Quick start

```bash
cp .env.example .env
# Fill in database, Redis, JWT, AES, and first-admin values
docker compose up -d
```

- Frontend: `http://localhost`
- API: `http://localhost:8080/api`

The first administrator is created only from environment variables. The repository does not include default passwords, real reader data, private configuration, or production database addresses.

## Validate

```bash
./scripts/validate.sh
```

The validation baseline includes backend tests, frontend tests and production build, production npm audit, Flyway migration safety checks, shell syntax checks, and Docker Compose configuration validation.

## Documentation

- [Chinese README](README.md)
- [Architecture](ARCHITECTURE.md)
- [API contract baseline](docs/API_CONTRACT.md)
- [RBAC matrix](docs/RBAC_MATRIX.md)
- [Dependency scan](docs/DEPENDENCY_SCAN.md)
- [Contributing](CONTRIBUTING.md)
- [Security policy](SECURITY.md)

## License

MIT.
