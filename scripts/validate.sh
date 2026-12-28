#!/usr/bin/env bash
set -euo pipefail

root_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$root_dir"

if command -v /usr/libexec/java_home >/dev/null 2>&1; then
  java_home="$(/usr/libexec/java_home -v 17 2>/dev/null || true)"
  if [[ -n "$java_home" ]]; then
    export JAVA_HOME="$java_home"
    export PATH="$JAVA_HOME/bin:$PATH"
  fi
fi

echo "== Shell syntax =="
bash -n scripts/*.sh
if command -v shellcheck >/dev/null 2>&1; then
  shellcheck scripts/*.sh
fi
./scripts/check-migrations.sh

echo "== Backend tests =="
(cd library-system && mvn -B clean test)

echo "== Frontend dependencies and build =="
(cd vue-frontend && npm ci)
(cd vue-frontend && npm test)
(cd vue-frontend && npm audit --omit=dev --audit-level=high)
(cd vue-frontend && npm run build)

echo "== Docker Compose configuration =="
DB_PASSWORD=validation-only-database-password \
REDIS_PASSWORD=validation-only-redis-password \
JWT_SECRET=validation-only-jwt-secret-with-more-than-thirty-two-characters \
AES_SECRET_KEY=validation-only-aes-secret-key-32-bytes! \
BOOTSTRAP_ADMIN_PASSWORD=validation-only-bootstrap-password \
APP_VERSION=validation \
docker compose config --quiet

echo "Validation completed successfully."
