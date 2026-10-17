# Troubleshooting

## Spring Boot: connection refused on :8080

Start `Project2Application` in IntelliJ or `cd backend && ./gradlew bootRun`. Check `ss -ltnp | grep ':8080'` and `curl -i http://127.0.0.1:8080/api/health`. If IntelliJ runs Java on Windows rather than WSL, `127.0.0.1` may target the wrong environment.

## Failed to configure a DataSource / Access denied for user

MySQL must run (`sudo service mysql start`), schema `swe307_project2` must exist, app user `'swe307_app'@'127.0.0.1'` needs SELECT/INSERT/UPDATE/DELETE permissions, and `DB_PASSWORD` must be defined in the **backend process environment**. `.env.example` does not automatically apply settings. Never put a real password in a committed file.

## Unknown column 'img' / employee images return 500

Old bootstrap SQL lacked the `emp.img` column. New installations must use the updated `database/scott/schema.sql` and `data.sql`. Existing installations with an old schema require a one-time migration, NOT rerunning seed data:

```sql
ALTER TABLE emp ADD COLUMN img VARCHAR(255);
UPDATE emp SET img = CONCAT(LOWER(ename), '.jpg') WHERE img IS NULL;
```

If the column already exists, skip ALTER TABLE. Verify `SELECT empno, img FROM emp;`.

## Employee images return 404/502

Check `hdfs dfsadmin -report`, `hdfs dfs -ls /swe307/personnel/images`, and `curl -i 'http://127.0.0.1:9870/webhdfs/v1/swe307/personnel/images/smith.jpg?op=GETFILESTATUS'`. The endpoint uses the `img` field, not employee number as filename. Ensure WebHDFS is enabled and DataNode redirect works. Upload with `./scripts/upload-hdfs-images.sh`.

## Redis errors / stale values

Check `redis-cli ping`, `redis-cli EXISTS swe307:personnel:all`, `redis-cli HGETALL swe307:personnel:pending`. The cached list has a TTL, but **pending writes have no TTL**. Do not delete pending updates until MySQL sync is confirmed. `Synced` in the UI reflects absence of a pending Redis entry, not a full distributed transaction guarantee.

## Ollama errors / Nginx 504

Check `ollama list`, `curl http://127.0.0.1:11434/api/tags` and availability of `llama3.2`. Cold-model first responses can be slow. Increase `/api/` `proxy_read_timeout` in `nginx/project2.conf` (e.g. `180s`) if Nginx times out, then copy config and reload Nginx. Backend has a 3-minute Ollama HTTP request timeout.

## Frontend update not visible at localhost

`localhost:5173` is Vite dev mode; `localhost` is Nginx serving a static build. After changing frontend sources rerun `./scripts/deploy-frontend.sh`. Validate Nginx with `sudo nginx -t` and `curl -i http://127.0.0.1/api/health`.

## Reusing SCOTT initialization fails with duplicate keys

Seed SQL is intended for an **empty** schema once; it does not reset an existing DB. `scripts/setup-database.sh` deliberately refuses to run when SCOTT tables already exist. Back up important data before any reset; never drop a teammate's populated DB to fix a duplicate-key error.
