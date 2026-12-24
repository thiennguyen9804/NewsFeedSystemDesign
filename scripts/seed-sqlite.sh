#!/usr/bin/env bash
set -euo pipefail

DB_PATH="${1:-./data/newsfeed.db}"
mkdir -p "$(dirname "$DB_PATH")"
sqlite3 "$DB_PATH" < "$(dirname "$0")/seed-sqlite.sql"
echo "Seeded SQLite database at $DB_PATH"
