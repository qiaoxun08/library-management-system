#!/usr/bin/env bash
set -euo pipefail

base_url="${BASE_URL:-http://localhost:8080/api}"
runs="${RUNS:-10}"

measure() {
  local path="$1"
  local samples=()
  local timing

  for ((i = 0; i < runs; i++)); do
    timing="$(curl --fail --silent --show-error --output /dev/null \
      --write-out '%{time_total}' "$base_url$path")"
    samples+=("$timing")
  done

  printf '%s\n' "${samples[@]}" | awk -v path="$path" '
    NR == 1 { min = $1; max = $1 }
    { sum += $1; if ($1 < min) min = $1; if ($1 > max) max = $1 }
    END {
      printf "%s runs=%d avg=%.3fs min=%.3fs max=%.3fs\n", path, NR, sum / NR, min, max
    }
  '
}

measure /health
measure /ready
measure /version
