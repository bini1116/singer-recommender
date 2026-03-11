@echo off
setlocal

echo [1/6] Checking Docker...
docker --version >nul 2>nul
if errorlevel 1 (
  echo Docker is not available. Please install Docker Desktop first.
  exit /b 1
)

echo [2/6] Starting database container...
docker rm -f singer_db >nul 2>nul
docker run -d --name singer_db -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=singer_db mysql:8.0 --character-set-server=utf8mb4 --collation-server=utf8mb4_general_ci
if errorlevel 1 exit /b 1

echo [3/6] Waiting for MySQL to become ready...
set READY=
for /L %%i in (1,1,30) do (
  docker exec singer_db mysqladmin ping -uroot -proot >nul 2>nul
  if not errorlevel 1 (
    set READY=1
    goto :db_ready
  )
  timeout /t 2 /nobreak >nul
)

:db_ready
if not defined READY (
  echo MySQL did not become ready in time.
  docker logs singer_db
  exit /b 1
)

echo [4/6] Importing database dump...
type restore\singer_db.sql | docker exec -i singer_db mysql -uroot -proot singer_db
if errorlevel 1 exit /b 1

echo [5/6] Restoring uploaded files...
if not exist backend\uploads mkdir backend\uploads
xcopy /E /I /Y restore\uploads backend\uploads >nul

echo [6/6] Starting frontend and backend...
docker compose up -d --build
if errorlevel 1 exit /b 1

echo.
echo Done.
echo Site: http://localhost:8082
echo DB  : docker exec -it singer_db mysql -uroot -proot singer_db -e "SHOW TABLES;"

endlocal
