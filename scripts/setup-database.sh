#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
command -v mysql >/dev/null || { echo 'MySQL client missing' >&2; exit 1; }
# Bootstrap via local MySQL root socket authentication (Ubuntu's sudo mysql).
existing="$(sudo mysql -N -B -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='swe307_project2' AND table_name IN ('emp','dept','salgrade');")"
if [[ "$existing" != "0" ]]; then
  echo "SCOTT tables already exist ($existing). Refusing to re-seed. No changes made." >&2
  exit 1
fi
sudo mysql < "$ROOT/database/scott/schema.sql"
sudo mysql < "$ROOT/database/scott/data.sql"
sudo mysql -D swe307_project2 -e 'SELECT COUNT(*) AS employees FROM emp; SELECT COUNT(*) AS departments FROM dept; SELECT COUNT(*) AS grades FROM salgrade;'
echo 'Database ready. Create swe307_app MySQL account and configure DB_PASSWORD as described in docs/SETUP.md.'
