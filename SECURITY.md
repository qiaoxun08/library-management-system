# Security

Please report credential-like values, unsafe defaults, authorization bypasses, SQL injection risks, dependency vulnerabilities, or private data exposure through the repository issue tracker.

Do not include real secrets in a report. Redact values and describe the surrounding pattern instead.

## Security checks

- Frontend production dependencies: `npm audit --omit=dev --audit-level=high`
- Repository secrets: Gitleaks in CI
- Dependency changes: GitHub dependency review on pull requests
- Full Maven dependency scan: `docs/DEPENDENCY_SCAN.md`
- Database recovery: `scripts/backup-mysql.sh` and `scripts/restore-mysql.sh`

Security fixes should include a regression test and must preserve fail-closed
authorization behavior.
