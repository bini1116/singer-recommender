# API接口文档

## 接口概述

- 基础URL：`http://localhost:8080`
- 数据格式：JSON
- 字符编码：UTF-8

## 统一响应格式

```json
{
  "code": 200,
  "message": "成功",
  "data": {}
}
```

**状态码说明：**
- 200：成功
- 400：参数错误
- 401：未登录
- 403：无权限
- 404：资源不存在
- 500：服务器错误

---

## 一、认证接口

### 1.1 用户注册

**接口地址：** `POST /api/auth/register`

**请求参数：**
```json
{
  "username": "user1",
  "password": "123456",
  "email": "user1@test.com"
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 1,
    "username": "user1",
    "email": "user1@test.com",
    "role": "USER",
    "createTime": "2025-01-04 10:00:00"
  }
}
```

**错误码：**
- 400：参数校验失败
- 409：用户名或邮箱已存在

---

### 1.2 用户登录

**接口地址：** `POST /api/auth/login`

**请求参数：**
```json
{
  "username": "user1",
  "password": "123456"
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 1,
      "username": "user1",
      "email": "user1@test.com",
      "role": "USER",
      "avatar": "/avatar/default.jpg"
    }
  }
}
```

**错误码：**
- 400：参数错误
- 401：用户名或密码错误

---

### 1.3 获取当前用户信息

**接口地址：** `GET /api/auth/current`

**请求头：**
```
Authorization: Bearer {token}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "id": 1,
    "username": "user1",
    "email": "user1@test.com",
    "role": "USER",
    "avatar": "/avatar/default.jpg"
  }
}
```

---

## 二、歌手接口

### 2.1 获取歌手列表

**接口地址：** `GET /api/singers`

**请求参数：**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页数量，默认12 |
| keyword | string | 否 | 搜索关键词 |
| genre | string | 否 | 流派筛选 |
| sortBy | string | 否 | 排序字段：rating/favorite/time，默认rating |

**请求示例：**
```
GET /api/singers?page=1&size=12&genre=流行&sortBy=rating
```

**响应示例：**
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "records": [
      {
        "id": 1,
        "name": "周杰伦",
        "avatar": "/avatar/jay.jpg",
        "genre": "流行",
        "avgRating": 4.8,
        "favoriteCount": 1200,
        "viewCount": 5000,
        "description": "华语流行音乐天王"
      }
    ],
    "total": 100,
    "size": 12,
    "current": 1,
    "pages": 9
  }
}
```

---

### 2.2 获取歌手详情

**接口地址：** `GET /api/singers/{id}`

**响应示例：**
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "id": 1,
    "name": "周杰伦",
    "avatar": "/avatar/jay.jpg",
    "genre": "流行",
    "country": "中国台湾",
    "birthDate": "1979-01-18",
    "description": "周杰伦（Jay Chou），华语流行音乐天王...",
    "avgRating": 4.8,
    "favoriteCount": 1200,
    "viewCount": 5001,
    "isFavorited": false,
    "hasReviewed": false
  }
}
```

**说明：**
- `isFavorited`：当前用户是否已收藏（需登录）
- `hasReviewed`：当前用户是否已评价（需登录）
- 浏览量自动+1

---

### 2.3 添加歌手（管理员）

**接口地址：** `POST /api/singers`

**权限：** ADMIN

**请求头：**
```
Authorization: Bearer {token}
```

**请求参数：**
```json
{
  "name": "周杰伦",
  "genre": "流行",
  "country": "中国台湾",
  "birthDate": "1979-01-18",
  "description": "华语流行音乐天王",
  "avatar": "/avatar/jay.jpg"
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "添加成功",
  "data": {
    "id": 1
  }
}
```

**错误码：**
- 401：未登录
- 403：无权限（非管理员）

---

### 2.4 更新歌手（管理员）

**接口地址：** `PUT /api/singers/{id}`

**权限：** ADMIN

**请求参数：** 同添加歌手

**响应示例：**
```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

### 2.5 删除歌手（管理员）

**接口地址：** `DELETE /api/singers/{id}`

**权限：** ADMIN

**响应示例：**
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

---

## 三、评价接口

### 3.1 获取歌手评价列表

**接口地址：** `GET /api/reviews`

**请求参数：**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| singerId | long | 是 | 歌手ID |
| page | int | 否 | 页码 |
| size | int | 否 | 每页数量 |

**响应示例：**
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "records": [
      {
        "id": 1,
        "userId": 2,
        "username": "user1",
        "userAvatar": "/avatar/user1.jpg",
        "rating": 5,
        "content": "非常喜欢周杰伦的音乐！",
        "createTime": "2025-01-04 10:00:00"
      }
    ],
    "total": 50,
    "current": 1
  }
}
```

---

### 3.2 提交评价

**接口地址：** `POST /api/reviews`

**权限：** USER

**请求参数：**
```json
{
  "singerId": 1,
  "rating": 5,
  "content": "非常喜欢周杰伦的音乐！"
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "评价成功",
  "data": null
}
```

**错误码：**
- 401：未登录
- 400：已经评价过该歌手

---

### 3.3 获取我的评价

**接口地址：** `GET /api/reviews/my`

**权限：** USER

**响应示例：**
```json
{
  "code": 200,
  "message": "成功",
  "data": [
    {
      "id": 1,
      "singerId": 1,
      "singerName": "周杰伦",
      "singerAvatar": "/avatar/jay.jpg",
      "rating": 5,
      "content": "非常喜欢！",
      "createTime": "2025-01-04 10:00:00"
    }
  ]
}
```

---

## 四、收藏接口

### 4.1 收藏歌手

**接口地址：** `POST /api/favorites`

**权限：** USER

**请求参数：**
```json
{
  "singerId": 1
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "收藏成功",
  "data": null
}
```

---

### 4.2 取消收藏

**接口地址：** `DELETE /api/favorites/{singerId}`

**权限：** USER

**响应示例：**
```json
{
  "code": 200,
  "message": "取消收藏成功",
  "data": null
}
```

---

### 4.3 获取我的收藏

**接口地址：** `GET /api/favorites/my`

**权限：** USER

**响应示例：**
```json
{
  "code": 200,
  "message": "成功",
  "data": [
    {
      "id": 1,
      "name": "周杰伦",
      "avatar": "/avatar/jay.jpg",
      "genre": "流行",
      "avgRating": 4.8,
      "favoriteTime": "2025-01-04 10:00:00"
    }
  ]
}
```

---

## 五、推荐接口

### 5.1 热门推荐

**接口地址：** `GET /api/recommend/hot`

**请求参数：**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| limit | int | 否 | 数量，默认10 |

**响应示例：**
```json
{
  "code": 200,
  "message": "成功",
  "data": [
    {
      "id": 1,
      "name": "周杰伦",
      "avatar": "/avatar/jay.jpg",
      "genre": "流行",
      "avgRating": 4.8,
      "favoriteCount": 1200,
      "hotScore": 95.6
    }
  ]
}
```

**说明：**
- hotScore = avgRating * 0.6 + (favoriteCount / 100) * 0.4

---

### 5.2 个性化推荐

**接口地址：** `GET /api/recommend/personalized`

**权限：** USER

**请求参数：**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| limit | int | 否 | 数量，默认10 |

**响应示例：**
```json
{
  "code": 200,
  "message": "成功",
  "data": [
    {
      "id": 2,
      "name": "林俊杰",
      "avatar": "/avatar/jj.jpg",
      "genre": "流行",
      "avgRating": 4.7,
      "recommendReason": "你喜欢的流派"
    }
  ]
}
```

**说明：**
- 基于用户收藏的歌手流派进行推荐
- 排除已收藏的歌手

---

### 5.3 相似推荐

**接口地址：** `GET /api/recommend/similar/{singerId}`

**请求参数：**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| limit | int | 否 | 数量，默认6 |

**响应示例：**
```json
{
  "code": 200,
  "message": "成功",
  "data": [
    {
      "id": 2,
      "name": "林俊杰",
      "avatar": "/avatar/jj.jpg",
      "genre": "流行",
      "avgRating": 4.7
    }
  ]
}
```

**说明：**
- 推荐相同流派的歌手
- 按评分排序

---

## 六、管理接口

### 6.1 获取用户列表（管理员）

**接口地址：** `GET /api/admin/users`

**权限：** ADMIN

**响应示例：**
```json
{
  "code": 200,
  "message": "成功",
  "data": [
    {
      "id": 2,
      "username": "user1",
      "email": "user1@test.com",
      "role": "USER",
      "status": 1,
      "createTime": "2025-01-04 10:00:00"
    }
  ]
}
```

---

### 6.2 禁用/启用用户（管理员）

**接口地址：** `PUT /api/admin/users/{id}/status`

**权限：** ADMIN

**请求参数：**
```json
{
  "status": 0
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

---

### 6.3 获取统计数据（管理员）

**接口地址：** `GET /api/admin/statistics`

**权限：** ADMIN

**响应示例：**
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "totalUsers": 100,
    "totalSingers": 50,
    "totalReviews": 500,
    "totalFavorites": 1000,
    "todayNewUsers": 5,
    "todayNewReviews": 20
  }
}
```

---

## 七、错误码说明

| 错误码 | 说明 | 解决方案 |
|--------|------|----------|
| 200 | 成功 | - |
| 400 | 参数错误 | 检查请求参数 |
| 401 | 未登录 | 请先登录 |
| 403 | 无权限 | 需要管理员权限 |
| 404 | 资源不存在 | 检查资源ID |
| 409 | 数据冲突 | 如用户名已存在 |
| 500 | 服务器错误 | 联系管理员 |

---

## 八、接口调用示例

### 8.1 JavaScript (Axios)

```javascript
// 登录
axios.post('/api/auth/login', {
  username: 'user1',
  password: '123456'
}).then(res => {
  const token = res.data.data.token
  localStorage.setItem('token', token)
})

// 获取歌手列表（带Token）
axios.get('/api/singers', {
  headers: {
    'Authorization': `Bearer ${localStorage.getItem('token')}`
  },
  params: {
    page: 1,
    size: 12
  }
}).then(res => {
  console.log(res.data.data)
})
```

### 8.2 Java (RestTemplate)

```java
// 登录
LoginRequest request = new LoginRequest("user1", "123456");
ResponseEntity<Result> response = restTemplate.postForEntity(
    "http://localhost:8080/api/auth/login",
    request,
    Result.class
);
```

