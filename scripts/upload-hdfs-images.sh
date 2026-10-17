#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SOURCE="$ROOT/database/scott/images"
DEST='/swe307/personnel/images'
command -v hdfs >/dev/null || { echo 'hdfs CLI missing; configure HADOOP_HOME/PATH.' >&2; exit 1; }
[[ -d "$SOURCE" ]] || { echo "Missing image folder: $SOURCE" >&2; exit 1; }
shopt -s nullglob
images=("$SOURCE"/*.jpg)
if [[ ${#images[@]} -ne 14 ]]; then
  echo "Expected 14 JPGs, found ${#images[@]} (aborting)." >&2
  exit 1
fi
hdfs dfs -mkdir -p "$DEST"
hdfs dfs -put -f "${images[@]}" "$DEST/"
hdfs dfs -count "$DEST"
echo "Uploaded ${#images[@]} JPG files to $DEST"
