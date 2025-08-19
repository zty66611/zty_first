# 图片分析助手后端服务

这是图片分析助手应用的后端服务，基于Spring Boot开发，提供用户管理、图片上传和分析等功能。

## 技术栈
- Java 17
- Spring Boot 3.2.5
- Spring Security
- Spring Data JPA
- MySQL
- JWT认证

## 项目结构

```
src/main/java/com/example/vueimageuploadbackend/
├── model/            # 数据模型
├── repository/       # 数据访问层
├── service/          # 业务逻辑层
│   └── impl/         # 业务逻辑实现
├── controller/       # 控制器层
├── security/         # 安全认证相关
└── VueImageUploadBackendApplication.java  # 应用入口
```

## 功能模块

### 用户管理
- 用户注册
- 用户登录（JWT认证）
- 用户信息查询

### 图片管理
- 图片上传
- 图片查询
- 图片删除
- 图片分析

## 配置说明

主要配置文件位于 `src/main/resources/application.properties`，包括：
- 服务器端口配置
- 数据库连接配置
- JWT认证配置
- 文件上传限制配置
- CORS跨域配置

## API端点

### 用户API
- **注册用户**: POST /api/users/register
  - 请求体: {"username": "", "email": "", "password": ""}
  - 响应: 用户信息

- **用户登录**: POST /api/users/login
  - 请求体: {"username": "", "password": ""}
  - 响应: 用户信息 + JWT令牌

- **获取用户信息(按用户名)**: GET /api/users/username/{username}
  - 响应: 用户信息

- **获取用户信息(按邮箱)**: GET /api/users/email/{email}
  - 响应: 用户信息

### 图片API
- **上传图片**: POST /api/images/upload
  - 请求体: 包含文件的FormData
  - 响应: 图片信息

- **获取图片**: GET /api/images/{id}
  - 响应: 图片信息

- **获取用户图片**: GET /api/images/user/{username}
  - 响应: 图片列表

- **删除图片**: DELETE /api/images/{id}
  - 响应: 操作结果

- **分析图片**: POST /api/images/{id}/analyze
  - 响应: 分析结果

## 安全认证

本项目使用JWT (JSON Web Token) 进行用户认证：
1. 用户登录成功后，服务器返回JWT令牌
2. 后续请求需要在Authorization头中携带令牌: `Bearer {token}`
3. 服务器验证令牌有效性，并从中提取用户信息

## 数据库设计

### 用户表(users)
- id: 主键
- username: 用户名(唯一)
- password: 密码(加密存储)
- email: 邮箱(唯一)
- full_name: 全名
- created_at: 创建时间
- updated_at: 更新时间

### 图片表(images)
- id: 主键
- filename: 文件名
- filepath: 文件路径
- file_size: 文件大小
- content_type: 文件类型
- uploaded_at: 上传时间
- user_id: 关联用户ID
- analysis_result: 分析结果

## 运行指南

### 前提条件
- JDK 17或更高版本
- MySQL数据库

### 步骤
1. 创建MySQL数据库: `image_upload_db`
2. 修改`application.properties`中的数据库连接信息
3. 修改JWT密钥: `app.jwtSecret` (建议使用强密钥)
4. 使用Maven打包项目: `mvn clean package`
5. 运行jar包: `java -jar vue-image-upload-backend-0.0.1-SNAPSHOT.jar`

## 注意事项
- 确保JWT密钥安全存储，不要硬编码在公开代码中
- 生产环境中建议使用HTTPS协议
- 定期备份数据库和上传的图片文件