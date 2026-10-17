#!/usr/bin/env bash
set -uo pipefail
fail=0
check() { label="$1"; shift; if "$@" >/dev/null 2>&1; then printf '[OK] %s\n' "$label"; else printf '[FAIL] %s\n' "$label"; fail=1; fi; }
check 'MySQL :3306' bash -c 'timeout 2 bash -c "</dev/tcp/127.0.0.1/3306"'
check 'Redis ping' redis-cli ping
check 'NameNode WebHDFS :9870' curl -fsS --max-time 3 'http://127.0.0.1:9870/webhdfs/v1/?op=GETFILESTATUS'
check 'HDFS live DataNode' bash -c 'hdfs dfsadmin -report | grep -q "Live datanodes (1)"'
check 'SMITH image in HDFS' bash -c 'hdfs dfs -test -e /swe307/personnel/images/smith.jpg'
check 'Ollama tags :11434' curl -fsS --max-time 3 http://127.0.0.1:11434/api/tags
check 'Spring Boot health :8080' curl -fsS --max-time 3 http://127.0.0.1:8080/api/health
check 'Nginx proxy /api/health :80' curl -fsS --max-time 3 http://127.0.0.1/api/health
exit "$fail"
