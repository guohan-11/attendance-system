# AI 人脸识别考勤系统

一个课程项目：Spring Boot 后端 + Vue 3 前端，支持员工/部门管理、人脸录入与打卡、考勤记录、报表统计，以及基于大模型的考勤助手和文档问答。

## 技术栈

- 后端：Spring Boot 3.2、MyBatis-Plus、MySQL 8、OpenCV（JavaCV）LBPH 人脸识别、Spring AI
- 前端：Vue 3、Vite、Element Plus、Axios

## 目录

```text
demo/     Spring Boot 后端
vite/     Vue 3 前端
sql/      建表脚本与考勤演示数据
```

## 本地运行

环境要求：JDK 17、Maven 3.9+、Node.js 18+、MySQL 8。

1. 初始化数据库（默认库名 `attendance_clean`）：

   ```powershell
   mysql -uroot -p < sql/schema.sql
   mysql -uroot -p < sql/seed.sql
   ```

   `schema.sql` 只创建不存在的库和表；`seed.sql` 使用固定主键和 `INSERT IGNORE`，可重复执行。演示数据全部为虚构数据。

2. 复制配置并填写自己的值（`.env` 不提交到仓库）：

   ```powershell
   cd demo
   Copy-Item .env.example .env
   # 编辑 .env：必填 DB_PASSWORD；DASHSCOPE_API_KEY、SEARCH_API_KEY 可选
   # 如需启用 AI 助手/知识库问答，填写 DASHSCOPE_API_KEY 并把 DASHSCOPE_ENABLED 改为 true
   ```

3. 启动后端（在 `demo` 目录执行，人脸图片目录 `demo/faces/` 依赖当前工作目录）：

   ```powershell
   cd demo
   mvn spring-boot:run
   ```

4. 启动前端：

   ```powershell
   cd vite
   npm install
   npm run dev
   ```

前端默认运行在 http://localhost:3000，接口代理到 http://localhost:8080。

## 演示账号

| 用户名 | 密码 | 角色 |
| --- | --- | --- |
| admin | 123456 | admin |
| hr01 | 123456 | admin |
| user01 | 123456 | employee |

## 快速验证

1. 打开 http://localhost:3000，用 `admin / 123456` 登录。
2. 左侧进入“人员管理”，应看到 5 名演示员工；进入“设备管理”，应看到 3 台设备。
3. 进入“报表”，工号 `S001`、月份 `2026-12`，应返回：总次数 18、正常 12、迟到 2、旷工 2。
4. 人脸打卡需要先在“人员管理”里点“注册人脸”，用摄像头拍一张照片；没有摄像头时，打卡页会降级为定位打卡。
5. “AI 助手”和“知识库问答”需要配置 `DASHSCOPE_API_KEY` 并将 `DASHSCOPE_ENABLED=true`；不配置不影响其他功能。搜索类问题还需要 `SEARCH_API_KEY`。
