[![University Library Management System](assets/cover-en.png)](#role-tour)

[Xunqiao Showcase](https://xunqiao.xyz/projects#library-management-system) · [**Run the demo**](#run-the-demo) · [Role tour](#role-tour) · [Explore the code](#explore-the-code) · [简体中文](README.md)

**Two readers want the last copy. What happens if the librarian submits the return twice?** Follow one loan through Spring Boot, Vue 3 and MyBatis. Watch available copies go from `1 → 0 → 1`, then explore seat reservations, role checks and audit logs.

![Checking out the last copy, viewing the due date and returning the loan](assets/circulation.gif)

*The recording uses the Vue app with simulated API responses. Both paths below exercise the borrowing service.*

**Try the inventory test first** with JDK 17 and Maven. This [one-copy test](library-system/src/test/java/com/library/integration/DemoCirculationIntegrationTest.java) uses in-memory H2 and needs no Docker.

```bash
git clone https://github.com/qiaoxun08/library-management-system.git
cd library-management-system
mvn -f library-system/pom.xml -Dtest=DemoCirculationIntegrationTest test
```

It reruns setup during a loan, checks that a second reader cannot borrow the last copy, then returns the loan twice. For the full UI, continue from `./scripts/setup-demo-env.sh` in the same checkout.

## Run the demo

You need Docker with Compose v2 or newer, Bash, OpenSSL and curl. Start Docker first. The first build downloads images and dependencies. Use a trusted local environment with ports `80`, `8080`, `3306` and `6379` available.

```bash
git clone https://github.com/qiaoxun08/library-management-system.git
cd library-management-system
./scripts/setup-demo-env.sh
docker compose up -d --build --wait
./scripts/check-health.sh
```

On a fresh checkout, [the setup script](scripts/setup-demo-env.sh) creates a private `.env` and prints the credentials. Save the generated password locally. Run setup once. Readiness should report `UP` for both `database` and `redis`.

| Sign in locally | Account | First stop |
| --- | --- | --- |
| [Administrator](http://localhost/login) | `admin` | Choose the administrator role and open book management. |
| [Librarian](http://localhost/login) | `librarian` | Choose the librarian role and open circulation. |
| [Reader](http://localhost/student/login) | `20260001` | Look up a title and check your loans. |

Sign out between roles or use separate browser profiles.

<details>
<summary>Already have an environment, or a service is still starting?</summary>

- If `.env` exists, setup stops to protect it. Reuse the matching credentials and volumes. For an existing demo, start with `docker compose up -d --build --wait`.
- A long pause at `mvn dependency:go-offline -q` happens during dependency resolution, before services start. To see download progress, temporarily remove `-q` from the [backend Dockerfile](library-system/Dockerfile) and run `docker compose --progress plain build backend`.
- Run `docker compose ps` and `docker compose logs --tail=80 backend`. Compare [liveness](http://localhost:8080/api/health) with [readiness](http://localhost:8080/api/ready). Only readiness checks MySQL and Redis.
- If you change the frontend or API port in [Compose](docker-compose.yml), update the URLs accordingly. For example, use `BASE_URL=http://localhost:8081/api ./scripts/check-health.sh` if the API is mapped to 8081.
- Use `docker compose stop` to pause and `docker compose start` to resume. Keep `.env` private. For deployment, use [the environment template](.env.example) with fresh credentials and `DEMO_MODE=false`.

</details>

## Role tour

### Try a one-copy checkout

[Sample setup](library-system/src/main/java/com/library/bootstrap/DemoBookBootstrapRunner.java) requires both `DEMO_MODE=true` and `DEMO_SEED_BOOK=true` and an empty catalog. New demo configurations enable both. Turn off `DEMO_SEED_BOOK` to keep an emptied catalog empty across restarts.

1. **Find the sample** · With a fresh demo, go straight to the librarian account and look for *Micro City* (`DEMO-001`). If the catalog already has books, an administrator can [add a title](http://localhost/admin/books) with `1` total and available copy.
2. **Librarian** · Open [circulation](http://localhost/librarian/borrow). Select reader `20260001` and the new title. Confirm checkout.
3. **Reader** · Visit [my loans](http://localhost/reader/borrowings). Find the due date and note the loan ID. Look up the title to check its availability.
4. **Librarian** · Return it using the loan ID. Check the catalog again. The available count should be back at `1`.

<details>
<summary>Open all three workspaces, mobile view and login screens</summary>

| Reader | Administrator |
| --- | --- |
| ![Reader navigating the library](assets/demo-reader.gif) | ![Administrator exploring the dashboard](assets/demo-admin.gif) |

**Reader** · Catalog, renewals, seat reservations, check-in, reviews and notifications.

![Reader dashboard](assets/screenshots/reader-dashboard.jpg)

**Librarian** · Checkout, returns, reservation approvals and fines.

![Librarian dashboard](assets/screenshots/librarian-dashboard.jpg)

**Administrator** · Inventory, accounts, seat management, statistics and operation logs.

![Admin dashboard](assets/screenshots/admin-dashboard.jpg)

[Mobile view](assets/screenshots/reader-mobile.jpg) · [Staff login](assets/screenshots/admin-login.jpg) · [Reader login](assets/screenshots/reader-login.jpg)

</details>

## Explore the code

The [Vue router](vue-frontend/src/router/index.js) separates the three workspaces. [Nginx](vue-frontend/nginx.conf) proxies `/api` to Spring Boot. MyBatis persists the records in MySQL, Flyway manages schema changes, and Redis supports locks and caching.

The [circulation desk](vue-frontend/src/views/librarian/BorrowReturnView.vue) sends checkout requests to the [controller](library-system/src/main/java/com/library/controller/BorrowingController.java), which checks permissions. The service locks by book ID. [BookMapper](library-system/src/main/resources/mapper/BookMapper.xml) then applies this conditional update.

```sql
UPDATE book
SET available_count = available_count - 1
WHERE id = #{id} AND available_count > 0
```

If zero rows change, the service rechecks inventory and stops the checkout. On return, [a separate update](library-system/src/main/resources/mapper/BorrowingMapper.xml) only closes an active loan. Repeating the request returns the original loan without increasing stock again.

| Feature | Implementation | Tests and schema |
| --- | --- | --- |
| Duplicate returns | [Circulation service](library-system/src/main/java/com/library/service/impl/BorrowingServiceImpl.java) | [Borrow, renew and repeat returns](library-system/src/test/java/com/library/integration/BorrowingFlowIntegrationTest.java) |
| Seat conflicts | [Active seat and slot index](library-system/src/main/resources/db/migration/V7__transaction_integrity.sql) | [Reservation scenarios](library-system/src/test/java/com/library/integration/SeatReservationFlowIntegrationTest.java) |
| Reservation approvals | [Permission checks](library-system/src/main/java/com/library/aspect/PermissionAspect.java) | [Role matrix](docs/RBAC_MATRIX.md) |
| Audit logs | [Audit aspect](library-system/src/main/java/com/library/aspect/OperationLogAspect.java) | [Request IDs and outcomes](library-system/src/main/resources/db/migration/V8__audit_enrichment.sql) |

**Run a focused test** from the repository root with JDK 17 and Maven.

```bash
cd library-system
mvn -Dtest=BorrowingFlowIntegrationTest,SeatReservationFlowIntegrationTest,PermissionAspectTest test
```

The integration tests use H2. To check the full local development setup, run `./scripts/validate.sh` from the root with Node.js 22, npm and Docker Compose also installed. This includes dependency installation, audit and the frontend build.

[API contract](docs/API_CONTRACT.md) · [Backup](scripts/backup-mysql.sh) · [Restore](scripts/restore-mysql.sh) · [Dependency scan](docs/DEPENDENCY_SCAN.md)

For a bug report, include the role, action and expected outcome. Remove credentials and reader details first.

[Architecture](ARCHITECTURE.md) · [Contributing](CONTRIBUTING.md) · [Security](SECURITY.md) · [Changelog](CHANGELOG.md) · [MIT](LICENSE)

[![CI](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml) [![MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
