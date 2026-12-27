# AI 人脸识别考勤系统

一个课程项目：Spring Boot 后端 + Vue 3 前端，支持员工/部门管理、人脸录入与打卡、考勤记录、报表统计，以及基于大模型的考勤助手和文档问答（关键词检索片段后交给模型回答）。

## 项目截图

![AI 助手查询考勤](docs/screenshots/ai-assistant.png)

![知识库文档问答](docs/screenshots/knowledge-qa.png)

![考勤报表](docs/screenshots/report.png)

### 更多界面

| 登录 | 人员管理 |
| --- | --- |
| ![登录](docs/screenshots/login.png) | ![人员管理](docs/screenshots/employees.png) |
| 人脸注册 | 考勤打卡 |
| ![人脸注册](docs/screenshots/face-register.png) | ![考勤打卡](docs/screenshots/clock.png) |
| 我的打卡记录 | 考勤报表（员工 S004） |
| ![我的打卡记录](docs/screenshots/records.png) | ![考勤报表](docs/screenshots/report-s004.png) |

## 技术栈

- 后端：Spring Boot 3.2、MyBatis-Plus、MySQL 8、OpenCV DNN（JavaCV，YuNet 检测 + SFace 特征）人脸识别、DeepSeek 大模型（OpenAI 兼容接口）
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
   # 编辑 .env：必填 DB_PASSWORD；DEEPSEEK_API_KEY、SEARCH_API_KEY 可选
   # 如需启用 AI 助手/知识库问答，填写 DEEPSEEK_API_KEY 并把 DEEPSEEK_ENABLED 改为 true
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
3. 进入“报表”，工号 `S001`、月份 `2026-12`，应返回：总次数 18、正常 11、迟到 2、旷工 2、早退 2、外勤 1。
4. 人脸打卡需要先在“人员管理”里点“注册人脸”，正对摄像头拍照；建议给同一个人多注册几张不同角度的照片。打卡时会先用 YuNet 检测正脸、再用 SFace 特征与已注册照片比对，只有相似度达到阈值才通过；没有正脸或不是已登记人员都会提示失败，不会提交打卡记录。可通过弹窗中的“相似度”查看匹配程度。
5. “AI 助手”和“知识库问答”需要配置 `DEEPSEEK_API_KEY` 并将 `DEEPSEEK_ENABLED=true`；不配置不影响其他功能。AI 助手会把员工信息/考勤统计工具交给模型调用；联网搜索需要另外配置 `SEARCH_API_KEY`。

## 知识库问答说明

- 支持上传 PDF、DOCX、XLSX、PPTX、TXT、MD 等文本类文档，原文保存在 `knowledge_document` 表。
- 提问时后端会把文档按约 500 字分块（50 字重叠），先用关键词重叠度选出最相关的 Top 3 片段，再交给大模型回答；回答中会标注引用片段编号和文件名。
- 当前**没有使用向量数据库或 embedding**，`application.yml` 中也没有 Milvus 配置。配置 `DEEPSEEK_API_KEY` 并设置 `DEEPSEEK_ENABLED=true` 后，会把检索到的片段交给 DeepSeek 生成回答；未配置时上传功能仍可用，提问会提示“知识库问答未启用”。
- 该实现适合课程演示和中小规模文档；需要语义检索时再升级为 embedding + 向量库。

## 人脸识别说明

- 后端启动时从 `demo/faces/original/<员工ID>/` 读取已注册照片，提取 SFace 人脸特征并缓存在内存中；注册新照片后会重新加载。
- 检测模型为 OpenCV Zoo 的 `face_detection_yunet_2023mar.onnx`（MIT 许可），特征模型为 `face_recognition_sface_2021dec.onnx`（Apache 2.0 许可），文件及许可证位于 `demo/src/main/resources/models/`。
- 判定使用 cosine 相似度，阈值约 0.40；同一人的不同照片通常在 0.6 以上，陌生人通常在 0.2 以下。阈值可在 `FaceTrainingService.MATCH_THRESHOLD` 中调整。
- 旧版 LBPH 模型已移除，不需要重新训练模型文件；升级后重启后端即可使用已保存的照片。

## 隐私与数据说明

- 仓库不包含任何真实人脸照片。运行人脸注册后，图片会写入 `demo/faces/`，该目录已在 `.gitignore` 中忽略；请不要把人脸图片、真实姓名、手机号等隐私数据提交到 Git。
- `sql/seed.sql` 中的员工、设备、考勤记录均为演示用虚构数据。

## 测试

```powershell
cd demo
mvn test
```

现有测试为不依赖数据库和外部 API 的单元测试，覆盖登录校验、统一返回结构、知识库分块检索逻辑，以及人脸模型加载和无人脸图片检测。
