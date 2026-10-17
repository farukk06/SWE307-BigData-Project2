#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT/frontend"
command -v npm >/dev/null || { echo 'npm missing; install Node 24 first.' >&2; exit 1; }
npm ci
npm run build
sudo mkdir -p /var/www/swe307-project2
sudo cp -a dist/. /var/www/swe307-project2/
echo 'Frontend deployed to /var/www/swe307-project2 (Nginx must be configured and running).'
