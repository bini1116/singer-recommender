# 歌手推荐系统 - 后端

## 快速启动

### 1. 环境要求
- JDK 8+
- Maven 3.6+
- MySQL 8.0

### 2. 创建数据库并导入数据
```bash
# 创建数据库
CREATE DATABASE singer_db CHARACTER SET utf8mb4;

# 导入表结构和初始数据
mysql -u root -p singer_db < ../sql/init.sql
mysql -u root -p singer_db < ../sql/test_data.sql
```

### 3. 修改配置
编辑 `src/main/resources/application.yml`，修改数据库密码：
```yaml
spring:
  datasource:
    password: 你的MySQL密码
```

### 4. 启动项目
```bash
mvn spring-boot:run
```

启动成功后访问：http://localhost:8080

### 5. 测试接口

**测试账号：**
- 管理员：admin / admin123
- 普通用户：user1 / 123456

**示例请求：**

```bash
# 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 获取歌手列表
curl http://localhost:8080/api/singers?page=1&size=12
```

## 项目结构

```
backend/
├── src/main/java/com/singer/
│   ├── SingerApplication.java       # 启动类
│   ├── common/                      # 公共类
│   ├── config/                      # 配置类
│   ├── controller/                  # 控制层
│   ├── service/                     # 业务层
│   ├── mapper/                      # 数据访问层
│   ├── entity/                      # 实体类
│   ├── dto/                         # 数据传输对象
│   ├── vo/                          # 视图对象
│   ├── util/                        # 工具类
│   ├── exception/                   # 异常处理
│   └── interceptor/                 # 拦截器
└── src/main/resources/
    ├── application.yml              # 配置文件
    └── mapper/                      # MyBatis XML
```

## 已实现的接口

### 认证接口
- POST /api/auth/register - 用户注册
- POST /api/auth/login - 用户登录
- GET /api/auth/current - 获取当前用户信息

### 歌手接口
- GET /api/singers - 获取歌手列表
- GET /api/singers/{id} - 获取歌手详情
- POST /api/singers - 添加歌手（管理员）
- PUT /api/singers/{id} - 更新歌手（管理员）
- DELETE /api/singers/{id} - 删除歌手（管理员）

## 技术栈

- SpringBoot 2.7.18
- MyBatis-Plus 3.5.3
- MySQL 8.0.33
- JWT 0.9.1
- Lombok
- Hutool 5.8.22

## 常见问题

### 1. 启动失败：数据库连接错误
检查 `application.yml` 中的数据库配置，确保：
- 数据库已创建
- 用户名密码正确
- MySQL服务已启动

### 2. 接口返回401
- 检查是否携带Token
- Token格式：`Authorization: Bearer {token}`
- Token可能已过期，重新登录

### 3. 管理员接口返回403
确保使用管理员账号登录获取Token

## 开发指南

详细的开发文档请查看：`../docs/` 目录

