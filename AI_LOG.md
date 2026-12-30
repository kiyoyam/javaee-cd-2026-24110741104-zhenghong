# AI 协作日志（AI_LOG）

| 项目 | 内容 |
| --- | --- |
| 课程 | Java EE 及高级开发课程设计 |
| 学生 | 郑红（24110741104） |
| 仓库 | `javaee-cd-2026-24110741104-zhenghong`（原 `kiyoyam/IdeaProjects`） |
| 维护起始 | 2026-11-03 |
| 最近更新 | 2026-12-30 |

> 说明：本日志依据真实对话与仓库提交记录整理，如实记录 AI 参与的环节、提示要点、产出与采纳/修改情况。基础项目的最初提交（`e675450`，2026-11-03 18:29）早于本记录的 AI 协作会话，其原始生成方式未在本日志中臆测；与课程实验相关的 AI 使用另见 `实验报告/` 内各实验报告（实验一至三声明未使用 AI，实验四起逐项记录）。本日志不伪造提交时间、测试结果或教师评语。

---

## 1. 工具与使用范围声明

| 阶段 | 工具 | 涉及范围 |
| --- | --- | --- |
| 2026-11-03 ～ 2026-11-17 | DeepSeek Harness 编程助手（deepseek-flash 模型） | Git/GitHub 推送排查、跑腿员工作台与评价模块功能实现、本地构建与接口/界面验证 |
| 2026-12-01（依据仓库提交记录与实验报告整理） | IDEA 内 AI 编程助手 / AI 辅助排查（实验四起使用；实验一至三未使用） | `javaee8` 模块与实验报告、登录限流、CSV 导出、评价标签云、加急/倒计时、今日接单、管理后台任务状态筛选、数据库口令环境变量化；具体 prompt 摘要见 `实验报告/` |
| 2026-12-28 | DeepSeek Harness 编程助手 | 读取课程文件、规范仓库命名与结构、编写需求/设计/测试/部署文档与 AI_LOG、构建回归测试、GitHub 改名推送、课程平台提交 |
| 2026-12-29 | DeepSeek Harness 编程助手（deepseek-flash） | 按教师第 1 次评语整改：纯索引、Mermaid 语法修复、评价口径统一、SQL 实测与结构导出、测试 AC 覆盖矩阵与并发实测、AI_LOG 时段补核 |
| 2026-12-30 | DeepSeek Harness 编程助手（deepseek-flash） | 按教师第 2 次评语整改：补全术语表与 JavaEE8 分层图、README 技术栈纯文本、拆分认证 Servlet、工作台真实接口与空状态、评价标签筛选、健康检查 Actuator 风格、升级脚本实测与测试补强 |
| 2026-12-30（第 3 次评语） | DeepSeek Harness 编程助手（deepseek-flash） | 按教师第 3 次评语整改：提现手续费规则与落库、截止排序仅开放任务、健康检查/钱包接口统一、JWT 密钥环境变量化、配置样例、标签筛选分页与自接单验证、测试补强；另修复待接单取消退款与 CSV 筛选导出 |
| 2026-12-30（收尾补充） | DeepSeek Harness 编程助手（deepseek-flash） | “直接完整弄完”收尾：本地开发库备份并升级 v3、接口回归/并发压测脚本与 Playwright UI 用例固化到仓库并接入 GitHub Actions CI、验证 JavaEE8 Docker Compose 运行态、同步测试报告与文档 |
| 2026-12-30（提交范围澄清） | DeepSeek Harness 编程助手（deepseek-flash） | 按用户说明将答辩提纲从项目仓库移出，另存为仓库外独立文件，仓库只保留项目内容 |
| 2026-12-30（一键演示改造） | DeepSeek Harness 编程助手（deepseek-flash） | 让后端根路径托管前端构建产物，IDEA 只运行 ErrandApplication 后直接打开 `http://localhost:8080/`；本地 `.env` 自动导入与启动 URL 日志 |

**AI 使用原则**：AI 产出均需人工可解释、可复现验证；不伪造运行结果与提交时序；涉及依赖版本与安全配置的建议先核对项目基线（Spring Boot 2.7.18/javax、JavaEE 8/Tomcat 9）后再采纳。

---

## 2. 逐条协作记录

### 条目 A-01：Git 初始化与推送（2026-11-03）

| 项目 | 内容 |
| --- | --- |
| 时间 | 2026-11-03 通过 21:15～21:47 |
| 工具 | DeepSeek Harness（deepseek-flash） |
| 目的 | 将工作区 `E:\IdeaProjects\campus-errand` 项目提交并推送到 GitHub `kiyoyam/IdeaProjects` |
| 用户提示要点 | “我现在要在该GitHub上提交我工作区内的文件项目” |
| AI 产出摘要 | 检查工作区发现嵌套仓库与 `.idea`；修复 Git 安装缺少 `git-remote-https.exe`（从官方同版本 MinGit 补回）；修复 Windows 权限后；配置 `origin` 与 `main` 分支；提交 `e01d881`（固定 Lombok 1.18.48 兼容 JDK 17+）并通过合并无关历史（保留远程 README）推送 `156a892`。 |
| 采纳与修改情况 | 全部采纳：远程 `main` 已更新，README 与项目文件完整；未强制推送覆盖远程。 |
| 未采纳/注意事项 | 未采纳“直接把整个工作区（含外层空仓库/`.idea`）推送”的方案，改为仅以 `campus-errand` 为仓库根；未删除远程原有提交历史。 |

### 条目 A-02：跑腿员工作台与接单后直达（2026-11-05）

| 项目 | 内容 |
| --- | --- |
| 时间 | 2026-11-05 17:07～17:28 |
| 工具 | DeepSeek Harness（deepseek-flash） |
| 目的 | 优化界面与内容，解决“接单后可直接查看接单”的体验问题 |
| 用户提示要点 | “帮我对该项目进行优化，丰富多样内容，接单后可在目录直接查看接单，可参考各类接单跑腿APP进行构造” |
| AI 产出摘要 | 提交 `b595c1c`（17 files, +1128/-99）：新增 `/tasks/overview` 统计接口；任务广场支持 `latest/reward/deadline` 排序、加急标记、倒计时与快捷筛选；新增工作台（`Workbench.vue`，2026-12-30 迁至 `views/runner/HomeView.vue`）（数据卡片 + 进行中订单 + 推荐任务）；重写 `MyAccepted.vue`（状态分组、进度条、倒计时、发布者/接单时间）；`Layout.vue` 菜单角标随路由刷新；接单成功后弹窗引导查看我的接单；`TaskDetail.vue` 五段式时间线、接单时间与评分。后端编译、前端构建、接口链路与无头浏览器截图验证通过。 |
| 采纳与修改情况 | 已采纳并推送；实测后修复统计卡片 `xs` 断点导致竖排（改 `span`）。未改数据库结构，避免引入迁移。 |
| 未采纳/注意事项 | 未采纳“接单后直接跳离广场不留选择”的强制跳转，改为弹窗让用户选择“查看我的接单/继续逛广场”。 |

### 条目 A-03：评价模块升级为评分模板 + 评价中心（2026-11-17）

| 项目 | 内容 |
| --- | --- |
| 时间 | 2026-11-17 17:00～17:34 |
| 工具 | DeepSeek Harness（deepseek-flash） |
| 目的 | “将评价模式套进去，让用户在订单完成后可进行评价” |
| 用户提示要点 | “帮我优化该项目，将评价模式套格进去，让用户在订单完成后可进行评价” |
| AI 产出摘要 | 提交 `4e01b27`（22 files）：`evaluation` 表增加 `speed_rating/service_rating/quality_rating/tags/anonymous` 并提供 `upgrade_v2_evaluation.sql`；`EvaluationController/Service/Impl` 新增 `pending/received/sent/summary`；`RateDialog.vue` 评分模板（总评分 + 3 个维度：配送速度、服务态度、完成质量，10 个标签最多选 6、文字、匿名开关）；`EvaluationCenter.vue`（个人汇总、标签云、三标签页）；“我的接单”“我的发布”“工作台”增加去评价/待评价提醒入口；任务详情展示评价标签与匿名。使用真实 MySQL 完成发布→接单→配送→送达→确认→待评价→提交“总评分 + 3 个维度”评价→汇总统计的正确性验证，测试数据回滚。 |
| 采纳与修改情况 | 已采纳并推送；实测后去掉评分弹窗重复文案；数据库已在本地执行升级，测试数据已清理。 |
| 未采纳/注意事项 | 未采纳“在旧表上直接覆盖历史评价”的破坏性方案，改为向后兼容的新增字段+升级脚本；旧库需执行一次升级脚本（文档/README 已说明）。 |

### 条目 A-04：JavaEE8 实验模块、实验报告与安全/功能补齐（2026-12-01，依据提交与实验报告整理）

| 项目 | 内容 |
| --- | --- |
| 时间 | 2026-12-01（提交 `3ae8219` ～ `5fab2e2`） |
| 工具 | IDEA 内 AI 编程助手 / AI 辅助排查（实验四起使用；实验一至三未使用 AI，依据 `实验报告/`） |
| 目的 | 完成 JavaEE 8 课程实验：Servlet+JSP+JDBC+Tomcat 9 版本、实验报告、业务闭环与部署加固 |
| 提示/任务要点 | 按 JavaEE 8 基线（javax、Tomcat 9、JDK 8）实现；实验四 AI 辅助编程入门与选题；实验五核心业务闭环与 Docker 外部部署、AI 代码三层审查；实验六配对部署与 AI 辅助排查；实验七双向部署确认与加固（配置外置、健康检查、验证脚本）；实验八最终提交与总结。具体 prompt 摘要与 AI 输出/人工修改/运行验证记录见各实验报告。 |
| 产出摘要 | 新增 `javaee8/`（Servlet/JSP/JSTL/JDBC/Tomcat9、Docker、健康检查、verify.sh）；新增八次实验报告；提交 `273de59` 加急与倒计时、`9a8d482` 评价标签云、`4cf25e0` 管理后台任务状态筛选、`2813bff` 登录失败限流（10分钟5次锁定）、`bfae471` 任务 CSV 导出、`ab995de` 工作台今日接单统计、`a98f78e/f8f72bc` 报告更新、`b8a4ef8` 移除默认数据库口令并改环境变量、`5fab2e2` 报告最终刷新。 |
| 采纳与修改情况 | 已提交推送；实验一至三为手工训练未使用 AI；实验四起按“prompt 摘要—AI 输出—人工修改—运行验证”流程执行，报告中记录了未采纳的 AI 版本/部署建议（如升级 Boot 3/Jakarta、Tomcat 10 镜像等）。 |
| 未采纳/注意事项 | 未采纳与基线冲突的 AI 建议（`jakarta.*`、Tomcat 10、Spring Boot 3、凭据固化进镜像等）；具体未采纳理由见实验五/七/八报告。本条目按仓库提交记录整理，原始逐轮对话未在本日志中重复粘贴。 |

#### A-04 补充：2026-12-01 当日提交时间线（`git log` 核对）

| 时间（+08:00） | 提交 | 内容 |
| --- | --- | --- |
| 16:44 | `3ae8219` | 添加八份实验报告（郑红 / 24110741104 / 24 软工 2） |
| 17:05 | `7bc1fe9` | 新增 `javaee8` 模块（Servlet + JSP + JDBC + Tomcat 9）并更新实验报告包 |
| 17:08 | `f8f72bc` | 更新实验八提交数并重新打包八份实验报告 |
| 17:12 | `273de59` | 任务列表新增加急标记与截止倒计时 |
| 17:12 | `9a8d482` | 评价中心新增标签云统计 |
| 17:12 | `4cf25e0` | 管理后台支持按任务状态筛选 |
| 17:12 | `2813bff` | 登录失败限流（10 分钟 5 次锁定） |
| 17:12 | `bfae471` | 任务广场支持导出 CSV |
| 17:12 | `ab995de` | 工作台新增今日接单统计 |
| 17:15 | `a98f78e` | 提交数补齐至要求并刷新实验八检查结论与实验报告包 |
| 17:32 | `b8a4ef8` | 移除默认数据库口令，改为必填环境变量并给出明确报错 |
| 17:32 | `5fab2e2` | 口令项关闭、实验六补纪律行并刷新提交数与实验报告包 |

> **时段完整性核对（回应“缺少 12 月 1–27 日记录”）**：2026-12-01 的 AI 协作环节已按上表逐提交细化并对应实验报告；2026-12-02 至 2026-12-27 经 `git log` 核对**无新增仓库提交，也无本会话可核实的新增 AI 协作记录**。本日志按实事求是原则不为空白时段编造记录；若本人于该期间在仓库外使用 AI（如其他课程、个人测试），请据实补充到本日志或对应实验报告。

### 条目 A-05：课程提交合规整改与文档补齐（2026-12-28）

| 项目 | 内容 |
| --- | --- |
| 时间 | 2026-12-28 14:52 起 |
| 工具 | DeepSeek Harness（deepseek-flash） |
| 目的 | 按课程平台与五份课程文件要求完成课程设计提交：规范仓库名、补齐必备文件、推送并完成平台令牌/版本更新提醒 |
| 用户提示要点 | “课程设计是同一个仓库交三轮，不是在系统里上传三次文件…仓库名须为 javaee-cd-年份-学号-姓名拼音，仓库里要有 README、数据库脚本、AI_LOG、需求文档、架构与数据库文档…把代码推到 GitHub/Gitee…在我的作业找到 JAVA EE课程设计点版本更新提醒…学号 24110741104，姓名郑红” |
| AI 产出摘要 | 读取《考核内容及评分要点》《设计方案》《教学计划》《考核大纲》与《存在问题.xlsx》；确认问题为仓库名 `IdeaProjects` 不合规且缺 `AI_LOG`、需求文档、架构与数据库文档；新增 `docs/需求/需求规格说明书.md`、`docs/设计/架构设计说明书.md`、`docs/设计/数据库设计说明书.md`、`docs/设计/接口清单.md`、`docs/测试/测试用例与测试报告.md`、`docs/部署说明.md`、`docs/项目总结报告.md`、`docs/评审与迭代记录.md`、根目录 `AI_LOG.md`、`db/` 脚本副本（campus_errand.sql/upgrade_v2_evaluation.sql/javaee8_init.sql），更新 README（学生信息、目录索引、AI 使用声明、运行说明）；对当前代码执行后端编译、javaee8 打包、前端构建与临时数据库接口冒烟（17 项通过，测试库已删除）；将 GitHub 仓库改名并推送，平台填写仓库地址与令牌并提交版本更新提醒（平台操作结果以实际为准）。 |
| 采纳与修改情况 | 文档与脚本全部纳入版本管理并推送；未修改业务代码；README 与 db 脚本以当前实现为准。 |
| 未采纳/注意事项 | 未采纳“伪造分周提交/补写虚假迭代记录”的做法——`docs/评审与迭代记录.md` 如实记录现有提交与“待教师评语”；课程要求的三轮提交按“同一仓库持续迭代”执行，收到教师评语后再逐条整改推送并再次点版本更新提醒。 |

### 条目 A-06：教师第 1 次反馈整改与回归验证（2026-12-29）

| 项目 | 内容 |
| --- | --- |
| 时间 | 2026-12-29 08:42 起 |
| 工具 | DeepSeek Harness 编程助手（deepseek-flash） |
| 目的 | 按课程平台第 1 版持续迭代评语（快照 `176bc76`）逐条整改并再次提交版本更新提醒 |
| 用户提示要点 | 提供第 1 次评语截图：修复文档冗余与 Mermaid 语法；核对数据库脚本/导出实际表结构与设计文档；统一 README 与需求 FR-11 评价维度口径；改进提交信息与 PR 流程；检查 AI_LOG 12 月 1–27 日记录；测试用例覆盖需求文档全部 AC 验收标准 |
| AI 产出摘要 | ① `需求文档.md`、`架构与数据库文档.md` 改为纯索引，去掉重复正文；② 重写 `docs/设计/架构设计说明书.md` 1.1～1.3 三个 Mermaid 流程图为无子图、无嵌套引号的简单合法语法；③ 全仓库统一评价功能描述为“总评分 + 3 个维度（配送速度、服务态度、完成质量）”；④ 在隔离库 `campus_errand_schema_check` 实际执行 `db/campus_errand.sql`，用 `mysqldump --no-data` 导出 [`docs/设计/数据库实际结构导出.sql`](docs/设计/数据库实际结构导出.sql)，核对得到 `user/task/errand_order/settlement/withdrawal/evaluation` 6 张表（`withdrawal` 实际存在），在 `docs/设计/数据库设计说明书.md` 新增第 7 节实测校验记录；⑤ `docs/测试/测试用例与测试报告.md` 新增 AC-01～AC-08 覆盖矩阵、2026-12-29 双请求并发接单 3 轮实测（均一成功 200、一失败 400，每任务 1 条接单记录）及 SQL 实测记录；⑥ 本日志补齐 12-01 时间线与 12-02～12-27 无提交/无新增可核实 AI 协作说明；⑦ 本轮改动走功能分支 `fix/review-round1` 与 Pull Request（PR #1）流程合入 `main`，后续提交采用“模块: 动作+原因”格式 |
| 采纳与修改情况 | 已按评语修改文档与测试材料并复验；未改动业务代码与开发数据库；临时隔离库与临时脚本已清理。 |
| 未采纳/注意事项 | 未伪造 12 月 2–27 日的 AI 记录；未为回应“缺 withdrawal 表”而重复添加一张已存在的表，而是通过实际执行 SQL + 导出结构 + 文档核对记录澄清并存证；未升级框架/数据库版本。 |

### 条目 A-07：教师第 2 次反馈整改与回归验证（2026-12-30）

| 项目 | 内容 |
| --- | --- |
| 时间 | 2026-12-30 10:04 起 |
| 工具 | DeepSeek Harness 编程助手（deepseek-flash） |
| 目的 | 按课程平台第 2 版持续迭代评语（快照 `a5bc2d1`）逐条整改并再次提交版本更新提醒 |
| 用户提示要点 | 提供第 2 次评语截图：“严格按照图片中的评语完善修改和优化”——补全需求第 2 章术语表与 JavaEE8 1.2 分层图；核对 `upgrade_v2_evaluation.sql` 与数据库文档；README 技术栈改纯文本；拆分 JavaEE8 `AuthServlet` 并在 web.xml 配置路由；提交信息/PR 描述规范化；工作台“今日接单”真实接口与空状态；评价中心标签筛选；补测试覆盖；检查健康检查格式 |
| AI 产出摘要 | ① `docs/需求/需求规格说明书.md` 第 2 章补全术语表与状态枚举约定，FR-11 增加标签云点击筛选，AC-06 同步；② `docs/设计/架构设计说明书.md` 1.2 分层图补全认证 Servlet 拆分、Filter、Listener、Service、DAO、JDBC、JSP 回路，Mermaid v11 解析 4/4 通过；③ `README.md` 技术栈改为纯文本分项，并补充标签筛选与工作台真实数据说明；④ 实查 `upgrade_v2_evaluation.sql` 只 ALTER evaluation 增 5 列、不建 `evaluation_tag` 表，脚本注释与 `db/` 副本同步，数据库设计说明书新增第 8 节隔离库升级实测（7→12 列、仍 6 表、无 evaluation_tag）；⑤ 删除 `AuthServlet`，新增 `AuthLoginServlet`/`AuthRegisterServlet`/`UserInfoServlet`/`AuthRechargeServlet` 并在 `WEB-INF/web.xml` 配置路由（4 servlet / 5 mapping）；⑥ 工作台实现迁至 `frontend/src/views/runner/HomeView.vue`，真实 `/tasks/overview` 数据 + “今日接单”空状态；⑦ 主后端 `/evaluations/received`、`/sent` 增加 `tag` 精确筛选，前端与 JavaEE8 评价中心均可点击标签筛选并显示空状态；⑧ `HealthServlet` 改为 Actuator 风格 `status + components.db` JSON（DOWN 时 503），同步 verify.sh/DEPLOY/接口文档；⑨ 测试报告新增第 2 次反馈回归 RV2-01～RV2-08、TC-21～TC-24 与缺陷记录；⑩ 本轮走分支 `fix/review-round2` + PR #2，并补 PR 描述的影响范围/SQL 验证步骤 |
| 采纳与修改情况 | 已按评语完成并实测；未改动开发数据库；隔离测试库 `campus_errand_round2_check`、`campus_errand_upgrade_check` 已删除；临时校验文件已清理。 |
| 未采纳/注意事项 | 反馈路径 `javaee8/.../servlet/AuthServlet.java` 实际不存在（真实在 `web/` 包），按实际结构拆分；`evaluation_tag` 表实际不存在，不伪造新增表而是注明不影响现有标签字段并在脚本头部写明不建表；本机无 Tomcat 9，健康检查/拆分路由运行态未实测，仅完成 Maven 打包、web.xml 解析与代码核对，测试报告已如实标注。 |

### 条目 A-08：教师第 3 次反馈整改与回归验证（2026-12-30）

| 项目 | 内容 |
| --- | --- |
| 时间 | 2026-12-30 16:00 起 |
| 工具 | DeepSeek Harness 编程助手（deepseek-flash） |
| 目的 | 按课程平台第 3 版持续迭代评语（截图）逐条整改，补齐项目严谨性并再次提交版本更新提醒 |
| 用户提示要点 | “根据图片中内容进行修改完善，严格按照图片内评语指出的问题修改，确保整体完善度，以及项目的严谨”；评语涉及提现手续费、标签云点击后重置分页、截止排序混入取消任务、健康检查与钱包接口统一、发布者自接单校验、JWT 密钥硬编码、标签筛选测试与配置示例 |
| AI 产出摘要 | ① 加主/JavaEE8 提现手续费规则 `max(1.00, round(amount×1%,2))` 内扣、`actualAmount=amount−fee`、驳回全额退回，`withdrawal.fee` 落库并同步前端与 JSP；② `sort=deadline` 无状态筛选时仅返回 PENDING，显式状态优先，两端同步；③ 新增主系统 `HealthController`（`/api/health`）与 `WalletController`（`/wallet`、`availableBalance`），与 JavaEE8 `/health` 同构，旧钱包路径兼容；④ `jwt.secret` 改为 `${JWT_SECRET}` 无默认值，新增 `application.yml.example` 占位示例，文档同步并提示轮换历史密钥；⑤ `TaskServiceImpl.accept` 条件更新增加发布者自接兜底；⑥ 标签筛选前端原本已重置页码，补充注释并用 Playwright-core + Edge 实测第 2 页点击标签后回到第 1 页；⑦ 新增 `WithdrawalFeeTest`（JUnit 5，2 项）；⑧ 回归中修复 `settlement.runner_id` 待接单退款为空导致 500 的问题（全量脚本、导出、JavaEE8 `Long` 与 DAO、v3 升级脚本）；⑨ 修复 JavaEE8 CSV 导出忽略当前筛选/排序的问题；⑩ 测试报告新增 RV3-01～RV3-13、TC-25～TC-34、AC-09/AC-10 与缺陷 D-09～D-15，同步需求/设计/部署/总结/评审记录 |
| 采纳与修改情况 | 已按评语完成并实测：三端构建通过，后端单元测试 2 项 0 失败；主系统 8081 与隔离库 `campus_errand_round3_qa` 回归通过；JavaEE8 在临时 Tomcat 9.0.99（18080）以最终 WAR 实测 `/health`、登录跳转、钱包/管理页手续费、提现驳回、待接单取消退款、截止排序与 CSV 筛选导出；升级脚本在隔离库 `campus_errand_r3_upgrade_check` 演练通过；测试库与临时服务已清理。 |
| 未采纳/注意事项 | 反馈路径 `TagCloud.vue`、`OrderServiceImpl.java`、`WalletController.java`、`HealthCheckServlet.java` 在仓库中不存在，均定位到实际文件修改（`EvaluationCenter.vue`、`TaskServiceImpl.accept`、新增 `WalletController`、`HealthServlet` + 新增 `HealthController`）；标签分页重置与自接单前置校验原本已实现，未虚构为“新功能”，而是补充注释/兜底约束与可复现测试证据；未把测试用 `JWT_SECRET` 或数据库口令写进仓库；旧 JWT 密钥曾出现在历史提交，已在文档要求作废轮换，未改写 Git 历史。测试脚本为临时目录脚本，未纳入仓库/CI。 |

### 条目 A-09：收尾补充——自动化测试固化、CI 与本地库升级（2026-12-30）

| 项目 | 内容 |
| --- | --- |
| 时间 | 2026-12-30 16:48 起 |
| 工具 | DeepSeek Harness 编程助手（deepseek-flash） |
| 目的 | 用户要求“帮我直接完整弄完”：把上一轮留下的未覆盖项落实到仓库与 CI，完成本地开发库升级与可复核证据 |
| 用户提示要点 | “帮我直接完整弄完” |
| AI 产出摘要 | ① 备份本地开发库 `campus_errand` 后执行 `db/upgrade_v3_withdrawal_fee.sql`：7→8 列（新增 `fee`）、`settlement.runner_id` 可空、6 张表不变、历史 3 条提现/4 条结算保留且历史手续费 0.00；② 新增 `scripts/verify_round3_api.py`（纯标准库）：健康、钱包、提现手续费/到账/驳回/通过、截止排序、自接单、待接单退款、评价标签筛选、并发接单压测；本地隔离库执行全部 PASS，压测 20 任务×5 并发=100 请求、20 成功、80 拒绝；③ 新增 `e2e/`（Playwright Test + API 造数助手）：提现手续费预览与评价标签云分页重置，本地 Edge 通道 2 项通过；④ 新增 `.github/workflows/ci.yml`：后端单测+API/压测、前端构建+Chromium UI 回归、JavaEE8 WAR + Docker Compose `/health` 与 `/auth/login` 运行态；首个 run `52716456732` 三作业全部 success；⑤ README、测试报告（2.7 节 RV3-14～17、策略与结论）、部署说明、项目总结同步；答辩提纲为仓库外独立文件；⑥ 本地 CI 运行态验证后清理测试库/临时服务 |
| 采纳与修改情况 | 已全部纳入仓库并提交（分支 `test/round3-automation`，PR #4）；CI 中将 API 回归/压测与 Docker 运行态作为阻塞门禁式步骤；未修改业务代码语义，仅新增测试、CI 与文档。 |
| 未采纳/注意事项 | 本机没有 Docker 与 WSL，未在本地安装/运行 Docker，而是通过 GitHub Actions 的 Docker Compose 作业实际验证运行态并在文档中如实说明；未改写 Git 历史清理旧 JWT 密钥，只保留“必须作废轮换”的运维要求；未为扩大范围而实现真实支付、主系统登录限流等课程边界之外的特性；自动化覆盖仍为关键回归场景，不代表穷尽测试。 |

### 条目 A-10：提交范围澄清——答辩提纲移出仓库（2026-12-30）

| 项目 | 内容 |
| --- | --- |
| 时间 | 2026-12-30 17:12 起 |
| 工具 | DeepSeek Harness 编程助手（deepseek-flash） |
| 目的 | 按用户明确说明纠正提交范围：答辩提纲不交，提交的只有项目内容，相关答辩材料为单独文件 |
| 用户提示要点 | “答辩提纲不交，交的只有项目内容，相关答辩为单独文件” |
| AI 产出摘要 | 将 `docs/答辩/答辩提纲.md` 从 Git 仓库移除并删除空目录；内容原样另存到仓库外 `E:\IdeaProjects\答辩材料\答辩提纲.md`（移动前 SHA-256 一致）；同步清理 AI_LOG、评审与迭代记录中的表述，说明答辩提纲为仓库外独立文件；提交后仓库不再包含答辩提纲。 |
| 采纳与修改情况 | 已采纳执行；答辩提纲内容未丢失；未改动任何项目代码、数据库脚本、测试或 CI。 |
| 未采纳/注意事项 | 不再把答辩材料放入项目仓库或课程平台提交版本；独立答辩文件的后续编辑在仓库外进行。 |

### 条目 A-11：一键演示改造——后端托管前端与本地环境变量（2026-12-30）

| 项目 | 内容 |
| --- | --- |
| 时间 | 2026-12-30 18:19 起 |
| 工具 | DeepSeek Harness 编程助手（deepseek-flash） |
| 目的 | 按用户要求实现“只在 IDEA 运行后端，控制台给出网址，浏览器直接打开即可演示”，不再需要单独启动前端终端和手动设置密码变量 |
| 用户提示要点 | “帮我弄了直接让我可以演试时直接可以启动，我只用在idea里运行后生成网址我随后直接在浏览器打开” |
| AI 产出结果 | ① 后端上下文改为根路径 `/`，8 个控制器映射统一加 `/api` 前缀；`WebConfig` 拦截路径改为 `/api/**` 与 `/api/admin/**`，对外 API 路径保持不变；② 新增 `SpaController` 将 `/`、`/login`、`/workbench`、`/tasks` 等 Vue history 路由转发到 `index.html`；③ 重新构建前端并同步 `frontend/dist/**` 到 `backend/src/main/resources/static/`；④ 新增 `StartupUrlLogger`，启动日志打印 `演示入口（后端已托管前端）: http://localhost:8080/`、API 与 Swagger 地址；⑤ `application.yml` 可选导入项目根目录/`backend` 目录下的 `.env`（已 `.gitignore`），本机创建 `backend/.env` 提供 `MYSQL_PASSWORD` 与随机 `JWT_SECRET`（文档与仓库不记录明文）；⑥ `application.yml.example`、README、部署说明、接口清单、架构文档、项目总结、测试报告与 E2E/CI 默认地址同步；桌面演示流程与演讲稿同步改为一键启动说明 |
| 采纳与修改情况 | 已按需求完成并实测：`mvn test` 通过；不设置 `MYSQL_PASSWORD`/`JWT_SECRET` 环境变量、仅依赖 `backend/.env` 启动成功；`/`、`/login` 返回 200 HTML，`/api/health` 200，Swagger 302 到 `/swagger-ui/index.html`，未登录 `/api/tasks` 返回 401 业务 JSON，登录 API 200；在隔离库执行 API 回归与 20×5 并发压测全部通过；Playwright 2 项直接访问 `http://127.0.0.1:8080` 通过。README/部署/接口/架构/测试报告与桌面演示文档同步。 |
| 未采纳/注意事项 | 没有把真实数据库口令、JWT 密钥写入仓库或文档；`backend/.env` 仅存在于本机且被 `.gitignore` 忽略（需由使用者确认不被提交）；Swagger 地址由 `/api/swagger-ui.html` 改为 `/swagger-ui.html`，API 路径 `/api/**` 不变；演示主线仍只走主系统，JavaEE8 仍按 Q3 对照。 |

---

## 3. 未采纳的 AI 建议及理由汇总

| 建议（来源） | 未采纳原因 | 替代处理 |
| --- | --- | --- |
| 直接以当前工作区根目录整体推送（A-01） | 会带入外层 `.idea` 与无效嵌套仓库，且不符合“campus-errand 作为仓库根”的结构 | 仅将 `campus-errand` 作为仓库根推送，`.idea` 不纳入 |
| 强制覆盖远程历史以消除合并（A-01） | 远程已有 README 提交，强制推送有丢失历史风险 | 使用 `--allow-unrelated-histories` 合并且确认 README 一致 |
| 接单后强制跳走页面（A-02） | 会打断用户在广场继续浏览 | 接单成功弹窗，由用户选择查看我的接单或继续逛广场 |
| 直接覆盖旧评价表（A-03） | 历史数据兼容风险 | 新增可空字段+`upgrade_v2_evaluation.sql` 升级脚本 |
| 升级 Spring Boot 3 / Jakarta EE 10（实验四至八相关记录） | 与课程基线 Spring Boot 2.7.18/javax、JavaEE 8/Tomcat 9 冲突 | 保持 javax + Tomcat 9；在实验报告中记录冲突与判断 |
| 将数据库口令固化进 Docker 镜像或仓库（实验七记录、A-04/A-05） | 安全风险，且课程要求仓库不泄漏密钥 | 改为 `MYSQL_PASSWORD` / `DB_PASSWORD` 环境变量，未配置时明确报错 |
| 为凑提交次数伪造分周提交/AI 记录（A-05 自省） | 违反学术诚信与评分反伪造条款 | 仅如实记录当前提交与文档；后续按教师评语持续迭代并留痕 |

---

## 4. 可复核证据位置

| 内容 | 证据 |
| --- | --- |
| 提交历史 | `git log --oneline`（`e675450`…`5fab2e2` 及本次文档提交） |
| 工作台/评价代码 | `frontend/src/views/runner/HomeView.vue`（原 `Workbench.vue`，2026-12-30 迁移）、`MyAccepted.vue`、`EvaluationCenter.vue`、`components/RateDialog.vue`；`backend/src/main/java/com/campus/errand/vo/TaskOverviewVO.java`、`EvaluationController.java` 等 |
| 数据库升级 | `backend/sql/upgrade_v2_evaluation.sql`、`db/upgrade_v2_evaluation.sql`、`backend/sql/upgrade_v3_withdrawal_fee.sql`、`db/upgrade_v3_withdrawal_fee.sql` |
| 数据库实测结构 | `docs/设计/数据库实际结构导出.sql`、`docs/设计/数据库设计说明书.md` 第 7～9 节 |
| 安全与接口配置 | `backend/src/main/resources/application.yml`（`${MYSQL_PASSWORD}`/`${JWT_SECRET}` 无默认值）、`application.yml.example`、`HealthController.java`、`WalletController.java` |
| 实验报告与 AI 记录 | `实验报告/实验一…实验八.docx`（含实验四起 prompt 摘要、AI 输出、人工修改、运行验证记录与未采纳建议） |
| 本轮测试 | `docs/测试/测试用例与测试报告.md`（构建、17 项接口冒烟、AC 覆盖矩阵、并发与 SQL 实测、第 3 轮 RV3-01～RV3-13 与 JUnit/界面/JavaEE8 运行态结果） |
| 自动化回归与 CI | `scripts/verify_round3_api.py`、`e2e/`、`backend/src/test/java/com/campus/errand/service/impl/WithdrawalFeeTest.java`、`.github/workflows/ci.yml`；GitHub Actions run `52716456732`（三作业 success）；本地隔离库 `campus_errand_ci_local` 在验证后已删除 |
| 答辩材料（独立文件） | `E:\IdeaProjects\答辩材料\答辩提纲.md`（不在仓库内；仓库 `docs/答辩/` 已移除） |
| 课程要求核对 | `docs/需求/需求规格说明书.md`、`docs/设计/*`、`README.md`、本文件 |
