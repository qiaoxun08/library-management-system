# Smart Library Management System

> A full-stack library operations platform for books, borrowing, seats, reviews, notifications, RBAC, and auditability.

[![CI](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/qiaoxun08/library-management-system/actions/workflows/ci.yml) [![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

![Library dashboard preview](assets/library-dashboard.svg)

## Highlights

- Complete borrowing, reservation, seat, review, notification, fine, blacklist, and audit workflows.
- Clear reader, librarian, and administrator experiences.
- Spring Boot + Spring Security + MyBatis + MySQL + Redis.
- Vue 3 + Element Plus + ECharts + vue-i18n.
- Docker Compose, RBAC, JWT, XSS protection, operation logs, import/export, and 11 backend test classes.

## Quick start

```bash
cp .env.example .env
docker compose up -d
```

See `README.md` for manual setup, database migrations, architecture, and contribution guidelines.

## License

MIT.
