Windows 完整运行包说明

1. 先安装 Docker Desktop，并确保能执行 `docker` 和 `docker compose`。
2. 解压整个运行包到本地目录，例如：
   C:\Users\lenovo\Desktop\singer-full-runner
3. 打开 CMD，进入该目录。
4. 执行：
   windows_restore_and_run.cmd
5. 启动完成后访问：
   http://localhost:8082

目录说明：
- docker-compose.yml：容器编排文件
- backend/：后端源码与 Dockerfile
- frontend/：前端源码与 Dockerfile
- sql/：初始化 SQL
- restore/singer_db.sql：恢复用数据库导出
- restore/uploads/：恢复用上传文件
- .env：运行环境变量

如果脚本执行失败，可按以下顺序排查：
1. `docker pull mysql:8.0`
2. `docker compose build`
3. `docker compose up -d`
