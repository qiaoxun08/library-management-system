#!/usr/bin/env bash
set -euo pipefail

root_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$root_dir"

output="${1:-backups/library-$(date +%Y%m%d-%H%M%S).sql.gz}"
mkdir -p "$(dirname "$output")"

docker compose exec -T mysql sh -c \
  'export MYSQL_PWD="$MYSQL_ROOT_PASSWORD"; exec mysqldump --single-transaction --quick --routines --triggers -uroot library_system' \
  | gzip > "$output"

gzip -t "$output"
echo "Backup created: $output"
