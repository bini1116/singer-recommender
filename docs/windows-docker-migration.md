# Windows Docker Migration Guide

## Goal

Move the current singer recommendation system from macOS Docker to Windows Docker Desktop with:

- no database garbling
- no password loss
- no uploaded file loss
- no environment variable loss
- minimal runtime drift

## What To Move

Use the migration backup created by:

- [create_windows_migration_backup.sh](/Users/bine/Desktop/歌手推荐系统/scripts/create_windows_migration_backup.sh)

Each backup directory contains:

- `singer_db.sql`
- `.env`
- `uploads/`
- `singer-images.tar`
- `MANIFEST.txt`
- `SHA256SUMS.txt`

## Recommended Windows Target Path

Use a short ASCII path such as:

- `D:\singer-system`

Avoid Chinese desktop paths and synced cloud folders.

## Restore Steps On Windows

Open Docker Desktop first, then use Git Bash or WSL in the project root.

### 1. Restore env file and uploads

Copy backup artifacts back into the project:

```bash
cp backup/2026-03-07-windows-migration/.env .env
mkdir -p backend/uploads
cp -R backup/2026-03-07-windows-migration/uploads/. backend/uploads/
```

### 2. Load the same images

```bash
docker load -i backup/2026-03-07-windows-migration/singer-images.tar
```

### 3. Start database only

```bash
docker compose -p singer up -d db
```

Wait until the MySQL container is healthy.

### 4. Recreate the database with utf8mb4

```bash
docker compose -p singer exec -T db mysql -uroot -proot -e "DROP DATABASE IF EXISTS singer_db; CREATE DATABASE singer_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
```

### 5. Import the SQL dump

```bash
docker compose -p singer exec -T db mysql -uroot -proot singer_db < backup/2026-03-07-windows-migration/singer_db.sql
```

### 6. Start backend and frontend

```bash
docker compose -p singer up -d backend frontend
```

## Validation Checklist

### Character set

```bash
docker compose -p singer exec -T db mysql -uroot -proot -e "SHOW VARIABLES LIKE 'character_set_server'; SHOW VARIABLES LIKE 'collation_server';"
```

Expected:

- `utf8mb4`
- `utf8mb4_general_ci`

### Data counts

```bash
docker compose -p singer exec -T db mysql -uroot -proot singer_db -e "SELECT COUNT(*) AS singers FROM singer; SELECT COUNT(*) AS users FROM user; SELECT COUNT(*) AS favorites FROM favorite; SELECT COUNT(*) AS reviews FROM review;"
```

Compare the results with `MANIFEST.txt`.

### Login

- admin: `admin / admin123`
- user: `user1 / 123456`

### App URLs

- `http://localhost:8082`
- `http://localhost:8082/admin`

## Why This Preserves Data Correctly

- The SQL dump uses `mysqldump --default-character-set=utf8mb4`.
- The MySQL container is created with `utf8mb4` server settings from [docker-compose.yml](/Users/bine/Desktop/歌手推荐系统/docker-compose.yml).
- The backend JDBC URL also forces UTF-8/utf8mb4 settings from [application.yml](/Users/bine/Desktop/歌手推荐系统/backend/src/main/resources/application.yml).
- Passwords are stored in the database dump, so successful SQL restore preserves them.
- Uploaded files are preserved separately through `backend/uploads`.

## Important Rule

Do not copy the raw Docker volume from macOS to Windows as your primary migration method.

Use:

- SQL dump for MySQL data
- file copy for uploads
- `.env` copy for secrets
- optional Docker image archive for runtime parity
