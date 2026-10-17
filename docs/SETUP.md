# Teammate Setup - Windows 11 + WSL2 Ubuntu 22.04

These instructions recreate the known single-machine dev environment. Run Linux commands inside **Ubuntu WSL**, not PowerShell, unless explicitly noted. Do **not** copy another person's DB password, HDFS data directory, Redis dump or Ollama model cache.

## 1. Install the tools

In Windows PowerShell (administrator), install/enable WSL2 as needed: `wsl --install -d Ubuntu-22.04`. Restart if prompted. Enter Ubuntu using `wsl -d Ubuntu-22.04` in **PowerShell**. Install Git, Java 17 JDK, and build/network utilities in Ubuntu:

```bash
sudo apt update
sudo apt install -y git curl unzip zip openssh-server openssh-client rsync openjdk-17-jdk mysql-server redis-server nginx
java -version   # must report Java 17
```

Install Node.js **24** in WSL with [nvm](https://github.com/nvm-sh/nvm) following its official instructions, then `nvm install 24 && nvm alias default 24`. Verify `node -v` and `npm -v`. The project uses its own Gradle Wrapper; do not install Gradle globally.

Clone the repository **inside the WSL Linux filesystem** (do not develop under `/mnt/c`):

```bash
mkdir -p ~/projects && cd ~/projects
git clone https://github.com/farukk06/SWE307-BigData-Project2.git
cd SWE307-BigData-Project2
chmod +x backend/gradlew scripts/*.sh
```

If the repository is private, ensure the owner has granted your GitHub account access and authenticate using GitHub CLI or another supported Git credential manager.

## 2. MySQL database, user and credentials

Start MySQL and import only into a new/empty database:

```bash
sudo service mysql start
./scripts/setup-database.sh
```

**Do not rerun seed data on an existing populated database**; the script stops if any SCOTT tables already exist. To create a dedicated app account, open `sudo mysql` and execute (choose your own secure password):

```sql
CREATE USER 'swe307_app'@'127.0.0.1' IDENTIFIED BY 'REPLACE_WITH_LOCAL_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE ON swe307_project2.* TO 'swe307_app'@'127.0.0.1';
EXIT;
```

If the account already exists locally, use `ALTER USER 'swe307_app'@'127.0.0.1' IDENTIFIED BY 'NEW_PASSWORD';` instead of CREATE USER. Set the **same password** in the application process environment. Example for terminal boot run:

```bash
export DB_PASSWORD='REPLACE_WITH_LOCAL_PASSWORD'
cd backend
./gradlew bootRun
```

For IntelliJ IDEA, configure **Run > Edit Configurations > Project2Application > Environment variables** as `DB_PASSWORD=YOUR_LOCAL_PASSWORD`, then run the Spring Boot application. The variable must be set in the environment **that launches Spring Boot**. A `.env` file alone will not be read automatically. Avoid typing passwords in chat, screenshots or Git commits.

Validate database counts before starting the backend:

```bash
sudo mysql -D swe307_project2 -e 'SELECT COUNT(*) AS employees FROM emp; SELECT COUNT(*) AS departments FROM dept; SELECT COUNT(*) AS grades FROM salgrade; SELECT empno,img FROM emp ORDER BY empno;'
```

Expect 14 employees, 4 departments, 5 grades; `img` is populated for all 14 employees.

## 3. Redis

```bash
sudo service redis-server start
redis-cli ping   # PONG
```

The list-cache key is `swe307:personnel:all`; pending writes are stored in the Redis hash `swe307:personnel:pending`. Pending updates have no TTL. Avoid `FLUSHALL` on an active database; it can discard unsynchronized changes. Settings in `application.properties` assume `127.0.0.1:6379`.

## 4. Hadoop HDFS (single-node 3.4.2)

Install Hadoop **3.4.2** from the [official Apache Hadoop releases](https://hadoop.apache.org/releases.html) and verify the archive with the publisher's checksum/signature. The known working layout is `/usr/local/hadoop`, with `HADOOP_HOME=/usr/local/hadoop`. Install JDK 17, enable passwordless SSH for the current Linux account if needed by `start-dfs.sh`, and configure Hadoop's `etc/hadoop/hadoop-env.sh` `JAVA_HOME` to the actual JDK 17 path (`readlink -f "$(which java)"` helps locate it).

In `etc/hadoop/core-site.xml` ensure the following configuration is represented:

```xml
<configuration>
  <property><name>fs.defaultFS</name><value>hdfs://localhost:9000</value></property>
</configuration>
```

In `etc/hadoop/hdfs-site.xml` set single-node replication and WebHDFS:

```xml
<configuration>
  <property><name>dfs.replication</name><value>1</value></property>
  <property><name>dfs.webhdfs.enabled</name><value>true</value></property>
</configuration>
```

The `hdfs namenode -format` command is **only for an entirely new HDFS installation** and **erases access to the existing namespace** if reapplied. Follow the official [single-node setup guide](https://hadoop.apache.org/docs/r3.4.2/hadoop-project-dist/hadoop-common/SingleCluster.html) for NameNode/DataNode storage paths, SSH setup and initial formatting. Never format an already initialized NameNode.

Configure `HADOOP_HOME` and `PATH` in `~/.bashrc`, then restart the shell and run:

```bash
start-dfs.sh
jps                     # NameNode, DataNode, SecondaryNameNode
hdfs dfsadmin -report   # Live datanodes (1)
./scripts/upload-hdfs-images.sh
curl -fsS 'http://127.0.0.1:9870/webhdfs/v1/swe307/personnel/images/smith.jpg?op=GETFILESTATUS'
```

The 14 `.jpg` images are already tracked in `database/scott/images` and do not need separate ZIP downloads. The Spring Boot service reads through WebHDFS on `127.0.0.1:9870`. If your cluster advertises a hostname the Spring Boot process cannot resolve, fix Hadoop host/network settings rather than changing the file names.

## 5. Ollama / Llama 3.2

Install Ollama **inside WSL** using [official instructions](https://ollama.com/download/linux). Start its service as appropriate (`ollama serve` in a dedicated terminal or the configured system service), then:

```bash
ollama pull llama3.2
ollama list
curl -fsS http://127.0.0.1:11434/api/tags
```

The model is roughly 2 GB of downloaded weights. Ollama and the Spring Boot backend should run in the **same WSL environment** using the project's default `127.0.0.1` URLs. Avoid running both a service and a manual `ollama serve` on port 11434.

## 6. IntelliJ IDEA and backend

Open the WSL project folder from IntelliJ IDEA on Windows, e.g. `\\wsl.localhost\Ubuntu-22.04\home\YOUR_USER\projects\SWE307-BigData-Project2`. Link `backend/build.gradle` as a Gradle project. Select **Java 17** for Project SDK/Gradle JVM (verify which runtime IntelliJ actually launches, particularly for WSL remote paths). Use Gradle Wrapper 8.14.3. Configure `DB_PASSWORD` on the Spring Boot run configuration. Start backend and check:

```bash
curl -fsS http://127.0.0.1:8080/api/health
curl -fsS http://127.0.0.1:8080/api/personnel
curl -I http://127.0.0.1:8080/api/personnel/7369/image
```

The app expects MySQL 3306, Redis 6379, WebHDFS 9870 and Ollama 11434 on WSL localhost. If IntelliJ launches Java on **Windows instead**, localhost and environment behavior can differ: prefer a WSL Java process (or configure consistent host addresses) before debugging APIs.

## 7. React development

In a second WSL terminal:

```bash
cd ~/projects/SWE307-BigData-Project2/frontend
npm ci
npm run dev
```

Open `http://localhost:5173` on Windows. Vite proxies `/api` to Spring Boot on 8080. To check release build: `npm run build`.

## 8. Nginx production-style serving (optional during development)

Ensure `nginx/project2.conf` is in your cloned checkout. Nginx config listens on **port 80**, serves `/var/www/swe307-project2` and forwards `/api/` to `127.0.0.1:8080`. Use a copy instead of a symlink to a user's home directory to avoid file access or permissions surprises:

```bash
sudo cp nginx/project2.conf /etc/nginx/sites-available/swe307-project2
sudo ln -sfn /etc/nginx/sites-available/swe307-project2 /etc/nginx/sites-enabled/swe307-project2
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t
sudo service nginx start
./scripts/deploy-frontend.sh
sudo nginx -s reload
```

Open `http://localhost` for Personnel and `http://localhost/chat` for Chat. Each time frontend source code changes, rerun `./scripts/deploy-frontend.sh`; Nginx serves built static files, not Vite hot reload.

## 9. End-to-end verification

```bash
./scripts/check-services.sh
curl -fsS http://127.0.0.1/api/health
curl -fsS 'http://127.0.0.1:9870/webhdfs/v1/swe307/personnel/images/smith.jpg?op=GETFILESTATUS'
```

Confirm that the personnel page loads 14 records with photos, Redis GET produces a miss followed by a hit, a salary edit appears as Pending Sync then Synced (default 20-second delay after prior sync), and MySQL reflects the final value. Test a short Ollama message in `/chat`. Restore changed SCOTT salaries if you need an unchanged sample dataset.
