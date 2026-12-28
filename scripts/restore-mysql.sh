#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 1 ]]; then
  echo "Usage: $0 <backup.sql.gz>" >&2
  exit 2
fi

if [[ "${RESTORE_CONFIRM:-}" != "RESTORE" ]]; then
  echo "Set RESTORE_CONFIRM=RESTORE to replace the current database." >&2
  exit 2
fi

backup_file="$1"
if [[ ! -f "$backup_file" ]]; then
  echo "Backup file not found: $backup_file" >&2
  exit 2
fi
gzip -t "$backup_file"

root_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$root_dir"

pre_restore="backups/pre-restore-$(date +%Y%m%d-%H%M%S).sql.gz"
./scripts/backup-mysql.sh "$pre_restore"

gunzip -c "$backup_file" \
  | docker compose exec -T mysql sh -c \
    'export MYSQL_PWD="$MYSQL_ROOT_PASSWORD"; exec mysql -uroot library_system'

echo "Restore completed from: $backup_file"
echo "Pre-restore snapshot: $pre_restore"
