# Contributing

Thanks for helping improve the project. Keep changes focused, explain the user-facing result, and make review evidence easy to reproduce.

## Local workflow

```bash
./scripts/setup-demo-env.sh
docker compose up -d
./scripts/validate.sh
```

For production-like work, replace the generated demo values in `.env` and keep `DEMO_MODE=false`.

## Before opening a PR

- Preserve role permissions, data ownership, and API contracts.
- Add or update tests for backend behavior and user-visible UI changes.
- Keep migrations ordered and explain rollback impact.
- Include screenshots or a short recording for visual changes.
- Never commit secrets, real school/reader/borrowing data, private configuration, or database dumps.

## Review checklist

- [ ] Reader, librarian, and administrator flows still work.
- [ ] Authorization changes fail closed.
- [ ] Migrations and constraints are explicit.
- [ ] UI remains responsive, localized, keyboard accessible, and readable in dark mode.
- [ ] Documentation and changelog are updated when needed.
