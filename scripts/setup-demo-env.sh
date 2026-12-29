#!/usr/bin/env bash
set -euo pipefail

root_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$root_dir"

if [[ -f .env ]]; then
  echo ".env already exists; refusing to overwrite it." >&2
  exit 1
fi

db_password="$(openssl rand -base64 24)"
redis_password="$(openssl rand -base64 24)"
jwt_secret="$(openssl rand -base64 48)"
aes_secret="$(openssl rand -base64 32)"
demo_password="$(openssl rand -base64 18)"

umask 077
set -o noclobber
cat > .env <<EOF
DB_PASSWORD=${db_password}
REDIS_PASSWORD=${redis_password}
JWT_SECRET=${jwt_secret}
AES_SECRET_KEY=${aes_secret}
BOOTSTRAP_ADMIN_USERNAME=admin
BOOTSTRAP_ADMIN_PASSWORD=${demo_password}
DEMO_MODE=true
DEMO_SEED_BOOK=true
DEMO_LIBRARIAN_USERNAME=librarian
DEMO_READER_ID=20260001
DEMO_USER_PASSWORD=${demo_password}
APP_VERSION=local-demo
EOF

echo "Local demo environment created: .env"
echo "Administrator: admin / ${demo_password}"
echo "Librarian:     librarian / ${demo_password}"
echo "Reader:        20260001 / ${demo_password}"
echo "Empty catalog? Search for DEMO-001 to borrow the only copy."
echo "Keep .env private and do not commit it."
