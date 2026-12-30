# 校园跑腿任务发布与接单系统

> **Java EE 及高级开发课程设计**  
> 学生：郑红（学号 24110741104，24 软工 2 班）  
> 仓库：`javaee-cd-2026-24110741104-zhenghong`  
> 指导教师：骆霄

一个完整的校园跑腿任务平台，覆盖 **任务发布 → 接单 → 配送 → 送达 → 确认结算 → 双方评价** 全流程。学生发布跑腿任务并冻结报酬，跑腿员接单完成配送，发布者确认完成后自动结算，双方可进行“总评分 + 3 个维度”评价并累积信用分。

---

## 一、功能概览

- **账号与权限**：注册/登录（JWT + BCrypt）、当前用户、模拟充值、管理员拦截；`javaee8` 版本含登录失败限流（10 分钟 5 次锁定）。
- **任务闭环**：发布任务冻结报酬、任务广场筛选/排序/分页（即将截止排序默认仅开放任务）、接单（并发安全条件更新，禁止自接）、开始配送、标记送达、发布者确认结算、取消退款。
- **接单后直达**：工作台首页（今日接单、进行中、已完成、收入、信用评分、推荐任务；全部对接真实接口并配空状态提示）、我的接单状态分组/进度条/倒计时、菜单角标、接单成功提示查看我的接单。
- **钱包与提现**：可用余额/冻结余额/收支统计、结算流水、模拟充值、提现申请（手续费 1%、最低 1 元，内扣）、管理员审批通过/驳回（驳回全额退回）。
- **评价中心（评分模板）**：订单完成后双方互评；评分方式统一为 **总评分 + 3 个维度**——总评分（1-5，必填）+ 3 个维度（配送速度、服务态度、完成质量，各 1-5，选填），另可填快捷标签（最多 6 个）、文字（≤500 字）并选择匿名；待评价/我收到的/我发出的；平均分、好评率、3 个维度均分、标签云；**标签云可点击按标签筛选评价（支持清除筛选与空结果提示）**。
- **任务广场**：关键词/分类/状态、最新/报酬最高/即将截止排序、24 小时内截止加急标记与倒计时。
- **管理后台**：用户检索、任务列表与状态筛选、结算记录、提现审批。
- **JavaEE8 实验模块**：`javaee8/` 使用 JavaEE 8（`javax.servlet.*`）+ JSP/JSTL + JDBC + Tomcat 9 实现同一业务，附 Dockerfile/docker-compose、健康检查（与主系统同构）、CSV 导出与 `scripts/verify.sh`。
- **接口约定**：主系统 `GET /api/health` 与 JavaEE8 `GET /health` 同构；`GET /wallet` 同时返回 `availableBalance` 与 `frozenBalance`（`/settlements/wallet` 兼容保留）。

---

## 二、技术栈

- **主后端**：Java 8 目标（JDK 17 实测运行），Spring Boot 2.7.18，MyBatis-Plus 3.5.7，MySQL 8.0，JWT（jjwt 0.9.1），BCrypt，springdoc-openapi 1.7.0。
- **前端**：Vue 3.4，Vite 5，Element Plus，Pinia，Vue Router，Axios。
- **JavaEE8 实验模块**：JavaEE 8（`javax.servlet.*`），JSP/JSTL，JDBC，Tomcat 9.0.x（不使用 Tomcat 10+ / Jakarta）。
- **工具**：Maven 3.9，IntelliJ IDEA 2026.1.3，Node.js / npm。

---

## 三、仓库目录结构

```text
campus-errand/                       # Git 根目录（GitHub 仓库名 javaee-cd-2026-24110741104-zhenghong）
├── README.md                        # 项目总览、启动说明、AI 使用声明
├── AI_LOG.md                        # AI 协作日志（提示要点、产出、采纳/修改、未采纳建议）
├── 需求文档.md                       # 需求文档纯索引（不重复正文）
├── 架构与数据库文档.md                # 架构/数据库文档纯索引（不重复正文）
├── .gitignore                       # 排除 node_modules、target、dist、IDE 等
├── .github/workflows/ci.yml          # CI：后端单测+API回归/并发压测、前端+UI回归、JavaEE8 Docker
├── scripts/verify_round3_api.py     # 可复现 API 回归与并发接单压测（仅 Python 标准库）
├── e2e/                             # Playwright UI 回归（提现手续费预览、评价标签分页重置）
├── db/                              # 数据库脚本副本（课程检查用）
│   ├── campus_errand.sql            # 主系统全量建库建表（含评价新字段）
│   ├── upgrade_v2_evaluation.sql    # 旧库升级评价字段
│   ├── upgrade_v3_withdrawal_fee.sql # 旧库升级：提现手续费字段、退款流水 runner_id 可空
│   └── javaee8_init.sql             # JavaEE8 模块建表
├── docs/
│   ├── 需求/需求规格说明书.md
│   ├── 设计/架构设计说明书.md
│   ├── 设计/数据库设计说明书.md
│   ├── 设计/接口清单.md
│   ├── 测试/测试用例与测试报告.md
│   ├── 部署说明.md
│   ├── 项目总结报告.md
│   └── 评审与迭代记录.md
├── backend/                         # Spring Boot 主后端
│   ├── pom.xml
│   ├── sql/campus_errand.sql · upgrade_v2_evaluation.sql · upgrade_v3_withdrawal_fee.sql
│   └── src/main/java/com/campus/errand/
│       ├── common/                  # Result、PageResult、异常、常量
│       ├── config/                  # WebConfig、MyBatis-Plus、Jackson、OpenAPI、DataInitializer
│       ├── controller/              # Auth/Task/Order/Settlement/Wallet/Health/Evaluation/Admin
│       ├── dto/ · entity/ · mapper/ · service/ · security/ · vo/
│       ├── resources/application.yml · application.yml.example（环境变量与密钥占位示例）
│       └── resources/static/        # 前端构建产物（后端根路径托管，IDEA 只运行后端即可演示）
│   └── src/test/                    # JUnit 5 单元测试（提现手续费边界）
├── frontend/                        # Vue3 + Vite 前端
│   ├── package.json · vite.config.js
│   └── src/{api,components,router,store,utils,views}
├── javaee8/                         # JavaEE8（Servlet+JSP+JDBC+Tomcat9）实验模块
│   ├── src/main/java/com/campus/errand/{dao,entity,filter,listener,service,util,web}
│   ├── src/main/webapp/{WEB-INF/views,static}
│   ├── sql/init.sql · DEPLOY.md · Dockerfile · docker-compose.yml · scripts/verify.sh
└── 实验报告/                         # 8 份实验报告 docx 与压缩包
```

---

## 四、快速启动

### 1. 数据库初始化

```bash
# 新库：创建 campus_errand 与 6 张表（已含评价新字段），不写入任何口令
mysql --default-character-set=utf8mb4 -u root -p < db/campus_errand.sql

# 如果是 2026-11-17 前的旧库，再执行一次增量升级脚本
mysql --default-character-set=utf8mb4 -u root -p campus_errand < db/upgrade_v2_evaluation.sql

# 第 3 轮新增：旧库升级提现手续费字段与退款流水可空 runner_id（不新建表）
mysql --default-character-set=utf8mb4 -u root -p campus_errand < db/upgrade_v3_withdrawal_fee.sql
```

首次启动后端且数据表为空时，`DataInitializer` 会自动写入演示账号与示例任务（见下节测试账号）。

### 2. 一键演示（推荐：只在 IDEA 运行后端）

前端构建产物已经打包到 `backend/src/main/resources/static/`，**由后端根路径托管**；日常演示不需要单独启动前端开发服务器。

1. 用 IntelliJ IDEA 打开 `backend`（或后端 Maven 项目），JDK 选择 17，运行 `com.campus.errand.ErrandApplication`。
2. 控制台会打印：
   `演示入口（后端已托管前端）: http://localhost:8080/`
3. 浏览器直接打开 **`http://localhost:8080/`**，用 `stu001 / runner001 / admin`（密码 `123456`）登录即可。

- 接口地址仍是 `http://localhost:8080/api/**`（与原 `context-path=/api` 时的外部路径完全一致）。
- 数据库默认 `jdbc:mysql://localhost:3306/campus_errand`；`MYSQL_PASSWORD` 与 `JWT_SECRET` 都没有默认值，必须由本机环境提供。`backend/.env`（已 `.gitignore`，不提交）可写：
  ```text
  MYSQL_PASSWORD=你的数据库口令
  JWT_SECRET=至少32个随机字符的JWT签名密钥
  ```
  应用启动时会自动导入项目根目录或 `backend` 目录下的 `.env`；环境变量仍然优先。模板见 `backend/src/main/resources/application.yml.example`。
- 命令行运行：在 `backend` 目录执行 `mvn spring-boot:run`（若没有 `.env`，先按上面设置环境变量）。
- 接口文档（Swagger）：`http://localhost:8080/swagger-ui.html`；健康检查：`GET http://localhost:8080/api/health`；钱包：`GET http://localhost:8080/api/wallet`（需 Bearer Token）。

### 3. 前端（Vue3 + Vite，仅开发/改界面时）

演示时无需启动本节。如果修改了前端代码，需要重新生成并同步到后端静态资源：

```bash
cd frontend
npm install
npm run dev       # 可选开发模式：http://localhost:5173，代理 /api → localhost:8080
npm run build     # 构建到 frontend/dist

# 将构建产物同步到后端，随后重启 IDEA 后端即可在 http://localhost:8080/ 看到最新界面
cd ..
xcopy /E /I /Y frontend\dist backend\src\main\resources\static
```

生产/演示模式下浏览器只访问 `http://localhost:8080/`，不需要打开 5173。

### 4. JavaEE8 实验模块（可选）

```bash
cd javaee8
mvn clean package -DskipTests
export DB_PASSWORD='你的数据库口令'      # 必填，无默认口令
# 将 target/campus-errand.war 部署到 Tomcat 9（详见 javaee8/DEPLOY.md 或 docs/部署说明.md）
```

### 5. 自动化测试（第 3 轮整改补充）

> 以下命令会注册随机测试用户并写入测试任务/评价，请只对**隔离测试库**执行；需要先在 8080 启动主后端。

```bash
# 主系统 API 回归 + 20 个任务 × 5 个并发接单请求压力测试（约 1 分钟）
python scripts/verify_round3_api.py --base http://127.0.0.1:8080/api \
  --stress-tasks 20 --stress-workers 5

# 与 JavaEE8 运行实例比较 /health JSON（JavaEE8 启动在 18080 时）
python scripts/verify_round3_api.py --javaee8-base http://127.0.0.1:18080 --javaee8-health-only

# 界面回归：后端 8080 启动后即可执行（后端已托管前端）；脚本通过 API 自行造数
cd e2e
npm install
npx playwright install chromium        # 本机已有 Edge 可跳过并设置 E2E_CHANNEL=msedge
npm test
```

Windows PowerShell 使用本机 Edge 时：`$env:E2E_CHANNEL='msedge'; npm test`（默认访问 `http://127.0.0.1:8080`；若要测 Vite 开发服务器可设置 `E2E_BASE_URL=http://127.0.0.1:5173`）。UI 用例覆盖提现弹窗手续费/预计到账预览、评价中心第 2 页点击标签云后回到第 1 页显示匹配记录。API 脚本覆盖健康检查、钱包字段、提现手续费内扣/到账/驳回/通过、截止排序状态过滤、发布者自接单、待接单取消退款、评价标签筛选与并发接单。新增 JUnit 测试：`cd backend && mvn test`（`WithdrawalFeeTest`）。

### 6. CI 与 Docker 验证

- `.github/workflows/ci.yml` 在 push `main`、Pull Request 和手动触发时运行三个并行作业：
  1. `backend-and-api`：MySQL 8.0 服务容器 → 导入 `db/campus_errand.sql` → 后端 `mvn test` → 启动后端（环境变量注入 `MYSQL_PASSWORD`/`JWT_SECRET`）→ 运行 API 回归与 20×5 并发压测；
  2. `ui-e2e`：独立 MySQL/后端 → 前端 `npm ci && npm run build` → 用后端托管的 SPA（8080）跑 Playwright Chromium 界面回归（上传失败截图/报告）；
  3. `javaee8-docker`：构建 `campus-errand.war` → `javaee8/docker-compose.yml` 启动 MySQL 8.0 + Tomcat 9 → 校验 `/health` JSON 与 `/auth/login` 可访问。
- 本机未安装 Docker 时可用 `docker compose -f javaee8/docker-compose.yml up -d --build`（需先 `cd javaee8 && mvn package -DskipTests` 并设置 `DB_PASSWORD`）；CI 作业会实际验证 Docker 运行态。

---

## 五、测试账号（仅课程演示）

| 账号 | 密码 | 角色 | 用途 |
| --- | --- | --- | --- |
| admin | 123456 | 管理员 ADMIN | 管理后台、提现审批 |
| stu001 | 123456 | 学生 STUDENT | 发布任务、确认完成、评价 |
| runner001 | 123456 | 跑腿员 RUNNER | 接单、配送、送达、评价 |

演示链路：`stu001 发布任务（先模拟充值） → runner001 登录工作台 → 任务广场接单（角标+1，可直达我的接单）→ 开始配送 → 标记送达 → stu001 确认完成（结算）→ 双方评价中心提交评价 → 查看汇总/标签云`。

> 演示口令仅用于课程环境，实际部署请更换；数据库口令与 JWT 签名密钥通过环境变量（本机开发也可写入已 gitignore 的 `backend/.env`）提供，提交仓库时不得写入任何密钥/口令。配置示例见 `backend/src/main/resources/application.yml.example`。

---

## 六、文档与课程材料索引

| 课程要求/材料 | 文件 |
| --- | --- |
| README | `README.md`（本文件） |
| 数据库脚本 | `db/campus_errand.sql`、`db/upgrade_v2_evaluation.sql`、`db/upgrade_v3_withdrawal_fee.sql`、`db/javaee8_init.sql`；源文件 `backend/sql/`、`javaee8/sql/` |
| AI_LOG | [`AI_LOG.md`](AI_LOG.md) |
| 需求文档 | [`docs/需求/需求规格说明书.md`](docs/需求/需求规格说明书.md) / 根目录索引 [`需求文档.md`](需求文档.md) |
| 架构与数据库文档 | [`docs/设计/架构设计说明书.md`](docs/设计/架构设计说明书.md)、[`docs/设计/数据库设计说明书.md`](docs/设计/数据库设计说明书.md)、[`docs/设计/接口清单.md`](docs/设计/接口清单.md) / 根目录索引 [`架构与数据库文档.md`](架构与数据库文档.md) |
| 测试 | [`docs/测试/测试用例与测试报告.md`](docs/测试/测试用例与测试报告.md) |
| 部署说明 | [`docs/部署说明.md`](docs/部署说明.md)、[`javaee8/DEPLOY.md`](javaee8/DEPLOY.md) |
| 工程总结 | [`docs/项目总结报告.md`](docs/项目总结报告.md) |
| 评审与迭代记录 | [`docs/评审与迭代记录.md`](docs/评审与迭代记录.md) |
| 实验报告 | `实验报告/`（8 份 docx 与压缩包） |

---

## 七、AI 工具使用声明

本项目为课程 AI 友好型设计，**如实声明使用了 AI 编程助手**：

- 2026-11-03 ～ 2026-11-17：使用 **DeepSeek Harness（deepseek-flash）** 协助 Git 推送排查、跑腿员工作台与评价模块开发、构建与接口/界面验证。
- 课程实验阶段（2026-12-01 前）：实验一至三为手工完成、未使用 AI；实验四起使用 IDEA 内 AI 编程助手进行代码生成/解释/审查与部署排查，具体 prompt 摘要、AI 输出、人工修改与运行验证见 `实验报告/`，并保持 JavaEE 8 / javax / Tomcat 9 基线（未采纳升级 Boot 3/Jakarta/Tomcat 10 等越线建议）。
- 2026-12-28：使用 DeepSeek Harness 按课程要求补齐需求/设计/测试/部署文档、AI_LOG 并执行构建与接口冒烟测试。

所有 AI 协作的提示要点、产出、采纳与修改、未采纳建议见 [`AI_LOG.md`](AI_LOG.md)。AI 生成内容均已在本机编译/运行/接口验证；答辩前需由本人逐项理解核心调用链与设计取舍。

---

## 八、主要依赖版本

Spring Boot 2.7.18 · MyBatis-Plus 3.5.7 · mysql-connector-java 8.0.33 · jjwt 0.9.1 · springdoc-openapi 1.7.0 · Vue 3.4 · Element Plus 2.7 · Vite 5.3；JavaEE8：Servlet 4.0 / JSTL / Tomcat 9 / JDK 8。
