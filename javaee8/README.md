# campus-errand-javaee8

校园跑腿任务发布与接单系统 —— **JavaEE 8（javax.servlet.*）+ JSP/JSTL + JDBC + Tomcat 9** 实现，
与仓库中 `backend`（Spring Boot 版）、`frontend`（Vue3 版）业务一致，用于课程实验与部署演示。

## 技术栈

| 层 | 技术 |
| --- | --- |
| 视图 | JSP + JSTL + EL |
| 控制 | Servlet 4.0（`javax.servlet.*`）、Filter |
| 业务 | Service 层，事务用 JDBC 手动提交/回滚 |
| 数据 | JDBC + `PreparedStatement`，MySQL 8 |
| 容器 | Tomcat 9.0.x（Java 8） |

## 功能

- 注册 / 登录 / 注销（`HttpSession`，密码 BCrypt）
- 任务广场：关键词、分类、状态、排序、分页；“即将截止”默认仅排待接单（PENDING）开放任务，显式状态筛选优先
- 发布任务：报酬校验、余额冻结、事务
- 接单、开始配送、标记送达、确认完成（结算）、取消退款
- 我的发布 / 我的接单 / 工作台统计
- 钱包：余额、冻结、充值、提现申请（手续费 1%、最低 1 元，内扣；到账金额=申请金额−手续费）、管理员审批与结算记录
- 评价中心：待评价、收到、发出、平均分（总评分 + 3 个维度 + 标签 + 匿名），标签云可点击按标签筛选
- 管理后台：用户启停、任务总览、提现审批、结算记录
- 健康检查 `/health`（Spring Boot Actuator 风格 `{"status":"UP","components":{"db":{"status":"UP","details":{...}}}}`，数据库不可用返回 503/DOWN）

## 目录

```
src/main/java/com/campus/errand
├── common? 无（异常用 service.BusinessException）
├── dao/         UserDao TaskDao OrderDao SettlementDao WithdrawalDao EvaluationDao
├── entity/      User Task Order Settlement Withdrawal Evaluation
├── filter/      EncodingFilter AuthFilter
├── listener/    InitDataListener
├── service/     AuthService TaskService WalletService EvaluationService AdminService
├── util/        DBUtil Jdbc RowMapper WebUtil
└── web/         AuthLoginServlet AuthRegisterServlet UserInfoServlet AuthRechargeServlet TaskServlet MyServlet WalletServlet EvalServlet AdminServlet ExportServlet HealthServlet
src/main/webapp
├── WEB-INF/views/*.jsp
├── WEB-INF/web.xml
└── static/css/style.css
```

## 本地运行

```bash
mysql --default-character-set=utf8mb4 -uroot -p < sql/init.sql
mvn clean package -DskipTests
cp target/campus-errand.war $CATALINA_HOME/webapps/ROOT.war
export DB_PASSWORD=你的口令        # 必填，代码与仓库中不保存口令
$CATALINA_HOME/bin/startup.sh
```

浏览器打开 <http://localhost:8080/auth/login>，账号见 `DEPLOY.md`。

## 基线声明

本项目使用 JavaEE 8 / `javax.*`，容器为 Tomcat 9；未使用 Tomcat 10+，未引入 `jakarta.*`。
