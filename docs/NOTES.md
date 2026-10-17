# Repository handoff notes

The SQL changes in this setup package are for **fresh installations**, not for replaying against an already populated DB. They preserve the original SCOTT row data and add the `img` filenames required by the current backend.

Before committing: compare the patch files with local edits, confirm `.gitignore` excludes credentials, and ensure all scripts are executable (`chmod +x scripts/*.sh`). Do not commit actual `.env` secrets or local MySQL/HDFS/Ollama state.
