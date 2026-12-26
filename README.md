# AI 人脸识别考勤系统

一个课程项目：Spring Boot 后端 + Vue 3 前端，支持员工/部门管理、人脸录入与打卡、考勤记录、报表统计，以及基于大模型的考勤助手和文档问答。

## 技术栈

- 后端：Spring Boot 3.2、MyBatis-Plus、MySQL 8、OpenCV（JavaCV）LBPH 人脸识别、Spring AI
- 前端：Vue 3、Vite、Element Plus、Axios

## 目录

```text
demo/     Spring Boot 后端
vite/     Vue 3 前端
```

## 本地运行

环境要求：JDK 17、Maven 3.9+、Node.js 18+、MySQL 8。

1. 复制配置并填写自己的值（`.env` 不提交到仓库）：

   ```powershell
   cd demo
   Copy-Item .env.example .env
   # 编辑 .env，填入 DB_PASSWORD、DASHSCOPE_API_KEY、SEARCH_API_KEY
   ```

2. 启动后端：

   ```powershell
   cd demo
   mvn spring-boot:run
   ```

3. 启动前端：

   ```powershell
   cd vite
   npm install
   npm run dev
   ```

前端默认运行在 http://localhost:3000，接口代理到 http://localhost:8080。

> 数据库建表与初始化数据脚本将在后续补充（`sql/schema.sql`、`sql/seed.sql`）。
