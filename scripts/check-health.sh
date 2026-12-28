#!/usr/bin/env bash
set -euo pipefail

base_url="${BASE_URL:-http://localhost:8080/api}"
curl --fail --silent --show-error "$base_url/health"
echo
curl --fail --silent --show-error "$base_url/ready"
echo
curl --fail --silent --show-error "$base_url/version"
echo
