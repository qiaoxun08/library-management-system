# Contributing

## Before opening a PR

- Keep the change focused on one behavior or capability.
- Preserve role permissions and API contracts.
- Add or update tests for backend behavior.
- Run `./scripts/validate.sh` before opening the PR.
- Never commit secrets, production URLs, real user data, or database dumps.

## Review checklist

- [ ] Reader, librarian, and administrator flows still work.
- [ ] Authorization changes fail closed.
- [ ] Database migrations are ordered and reversible where practical.
- [ ] UI remains responsive and localized.
- [ ] Documentation and changelog are updated when user-visible behavior changes.
