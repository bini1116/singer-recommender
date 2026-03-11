#!/usr/bin/env bash

set -Eeuo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PROJECT_NAME="singer"
DEFAULT_BACKUP_DIR="$PROJECT_ROOT/backup/$(date +%F)-windows-migration"
BACKUP_DIR="${1:-$DEFAULT_BACKUP_DIR}"
STOPPED_APP=0

log() {
  printf '[backup] %s\n' "$*"
}

require_command() {
  if ! command -v "$1" >/dev/null 2>&1; then
    printf '[backup] missing required command: %s\n' "$1" >&2
    exit 1
  fi
}

restart_app_if_needed() {
  if [[ "$STOPPED_APP" -eq 1 ]]; then
    log "Restarting backend/frontend after backup"
    docker compose -p "$PROJECT_NAME" up -d backend frontend >/dev/null
  fi
}

trap restart_app_if_needed EXIT

require_command docker
require_command shasum

cd "$PROJECT_ROOT"
mkdir -p "$BACKUP_DIR"

log "Stopping backend/frontend to freeze writes"
docker compose -p "$PROJECT_NAME" stop backend frontend >/dev/null
STOPPED_APP=1

log "Ensuring database container is healthy"
docker compose -p "$PROJECT_NAME" up -d db >/dev/null

DB_SQL="$BACKUP_DIR/singer_db.sql"
ENV_COPY="$BACKUP_DIR/.env"
UPLOADS_DIR="$BACKUP_DIR/uploads"
IMAGE_TAR="$BACKUP_DIR/singer-images.tar"
MANIFEST="$BACKUP_DIR/MANIFEST.txt"
CHECKSUMS="$BACKUP_DIR/SHA256SUMS.txt"

log "Dumping MySQL database to $DB_SQL"
docker compose -p "$PROJECT_NAME" exec -T db sh -lc \
  'exec mysqldump --default-character-set=utf8mb4 --single-transaction --routines --triggers --events -uroot -proot singer_db' \
  > "$DB_SQL"

if [[ -f .env ]]; then
  log "Copying .env"
  cp .env "$ENV_COPY"
  chmod 600 "$ENV_COPY"
else
  log "No .env file found, skipping copy"
fi

log "Copying backend/uploads"
mkdir -p "$UPLOADS_DIR"
if [[ -d backend/uploads ]]; then
  cp -R backend/uploads/. "$UPLOADS_DIR/" 2>/dev/null || true
fi

log "Exporting Docker images to $IMAGE_TAR"
docker save -o "$IMAGE_TAR" singer-backend:latest singer-frontend:latest mysql:8.0

log "Writing manifest"
{
  printf 'created_at=%s\n' "$(date '+%F %T %z')"
  printf 'project_root=%s\n' "$PROJECT_ROOT"
  printf 'git_commit=%s\n' "$(git rev-parse --short HEAD 2>/dev/null || printf 'unknown')"
  printf 'db_dump=%s\n' "$(basename "$DB_SQL")"
  printf 'env_copy=%s\n' "$(basename "$ENV_COPY")"
  printf 'uploads_dir=%s\n' "$(basename "$UPLOADS_DIR")"
  printf 'image_archive=%s\n' "$(basename "$IMAGE_TAR")"
  printf '\n[record_counts]\n'
  docker compose -p "$PROJECT_NAME" exec -T db mysql -uroot -proot singer_db -Nse \
    "SELECT CONCAT('singer_count=', COUNT(*)) FROM singer;
     SELECT CONCAT('user_count=', COUNT(*)) FROM user;
     SELECT CONCAT('favorite_count=', COUNT(*)) FROM favorite;
     SELECT CONCAT('review_count=', COUNT(*)) FROM review;"
} > "$MANIFEST"

log "Writing checksums"
{
  shasum -a 256 "$DB_SQL"
  if [[ -f "$ENV_COPY" ]]; then
    shasum -a 256 "$ENV_COPY"
  fi
  shasum -a 256 "$IMAGE_TAR"
} > "$CHECKSUMS"

log "Backup completed: $BACKUP_DIR"
