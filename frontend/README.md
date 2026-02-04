# 歌手推荐系统 - 前端

基于Vue 3 + Vite + Element Plus的现代化前端应用

## 快速开始

### 1. 安装依赖

```bash
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

访问：http://localhost:3000

### 3. 构建生产版本

```bash
npm run build
```

## 技术栈

- **Vue 3** - 渐进式JavaScript框架
- **Vite** - 下一代前端构建工具
- **Element Plus** - 基于Vue 3的组件库
- **Vue Router** - 官方路由管理器
- **Pinia** - 状态管理
- **Axios** - HTTP客户端

## 项目结构

```
frontend/
├── src/
│   ├── api/              # API接口封装
│   │   ├── auth.js       # 认证相关
│   │   └── singer.js     # 歌手相关
│   ├── stores/           # Pinia状态管理
│   │   └── user.js       # 用户状态
│   ├── router/           # 路由配置
│   │   └── index.js
│   ├── utils/            # 工具函数
│   │   └── request.js    # Axios封装
│   ├── views/            # 页面组件
│   │   ├── Layout.vue    # 布局组件
│   │   ├── Login.vue     # 登录页
│   │   ├── Home.vue      # 首页
│   │   ├── Singers.vue   # 歌手列表
│   │   ├── SingerDetail.vue  # 歌手详情
│   │   ├── Profile.vue   # 个人中心
│   │   └── Admin.vue     # 管理后台
│   ├── App.vue           # 根组件
│   └── main.js           # 入口文件
├── index.html
├── vite.config.js        # Vite配置
└── package.json
```

## 功能特性

### ✅ 已实现
- 用户登录/注册
- 歌手列表（搜索、筛选、排序）
- 歌手详情展示
- 管理员后台（歌手CRUD）
- 响应式设计
- 路由权限控制

### 🔄 待开发
- 评价功能
- 收藏功能
- 推荐功能
- 个人中心完善

## 环境变量

开发环境自动代理到后端：
- 后端地址：http://localhost:8080
- 前端地址：http://localhost:3000

## 测试账号

- **管理员**：admin / admin123
- **普通用户**：user1 / 123456

## 开发指南

### 添加新页面

1. 在`src/views/`创建页面组件
2. 在`src/router/index.js`添加路由配置
3. 如需认证，设置`meta: { requireAuth: true }`

### 添加新API

1. 在`src/api/`创建或编辑对应文件
2. 使用`@/utils/request`封装的axios实例
3. 自动处理Token和错误

### 状态管理

使用Pinia管理全局状态：
```javascript
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
console.log(userStore.user)
console.log(userStore.isLoggedIn)
```

## 注意事项

1. 确保后端服务已启动（端口8080）
2. 首次运行需要安装依赖
3. 使用Chrome等现代浏览器访问

## 常见问题

### 1. npm install失败
尝试使用淘宝镜像：
```bash
npm install --registry=https://registry.npmmirror.com
```

### 2. 接口请求失败
- 检查后端是否启动
- 检查浏览器控制台错误信息
- 确认Token是否有效

### 3. 路由跳转不生效
- 检查路由配置是否正确
- 确认是否有权限访问该路由

