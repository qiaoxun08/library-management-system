#!/usr/bin/env bash
set -euo pipefail

root_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
migration_dir="$root_dir/library-system/src/main/resources/db/migration"

migrations=()
while IFS= read -r migration; do
  migrations+=("$(basename "$migration")")
done < <(find "$migration_dir" -maxdepth 1 -type f -name 'V*.sql' | sort)
if [[ "${#migrations[@]}" -lt 2 || "${migrations[0]}" != V1__* ]]; then
  echo "Migration chain must start at V1 and contain multiple versions." >&2
  exit 1
fi

expected=1
for migration in "${migrations[@]}"; do
  version="${migration%%__*}"
  version="${version#V}"
  if [[ "$version" -ne "$expected" ]]; then
    echo "Expected V${expected}, found $migration" >&2
    exit 1
  fi
  ((expected += 1))
done

if grep -Einq 'DROP[[:space:]]+DATABASE|USE[[:space:]]+library_system|password[[:space:]]*[:=][[:space:]]*[^$[:space:]]' "$migration_dir"/*.sql; then
  echo "Destructive SQL or credential-shaped defaults found in migrations." >&2
  exit 1
fi

echo "Migration chain valid: ${#migrations[@]} files"
