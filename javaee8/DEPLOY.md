# 校园跑腿任务发布与接单系统（JavaEE 8 版）部署说明

## 1. 环境前提

- Linux 服务器或本机，Ubuntu 22.04 已验证
- JDK 1.8、Maven 3.8+
- MySQL 8.0（字符集 utf8mb4）
- Tomcat 9.0.x（**不要使用 Tomcat 10+**，本项目全部是 `javax.servlet.*`）

## 2. 初始化数据库

```bash
mysql --default-character-set=utf8mb4 -uroot -p < sql/init.sql
```

脚本只建库建表；演示账号 admin / stu001 / runner001（密码 123456）由应用首次启动时写入。

已有旧库（2026-12-30 第 3 轮之前）还需执行一次主系统提供的增量脚本（不新建表）：

```bash
mysql --default-character-set=utf8mb4 -uroot -p campus_errand < ../db/upgrade_v3_withdrawal_fee.sql
```

该脚本新增 `withdrawal.fee`（提现手续费 1%、最低 1 元，内扣）并令 `settlement.runner_id` 可空，支持待接单状态取消退款。新建库无需执行。

## 3. 构建

```bash
mvn clean package -DskipTests
# 产物：target/campus-errand.war
```

> 若全局 Maven settings.xml 激活了高版本 JDK profile，请加 `-Dmaven.compiler.source=8 -Dmaven.compiler.target=8`。

## 4. 数据库连接

应用从环境变量读取连接信息，**口令没有缺省值**，未设置时启动后访问会明确提示“数据库密码未配置”：

| 变量 | 说明 | 示例 |
| --- | --- | --- |
| `DB_URL` | JDBC 地址（不带参数也可以，程序会补） | `jdbc:mysql://127.0.0.1:3306/campus_errand` |
| `DB_USER` | 账号 | `root` |
| `DB_PASSWORD` | 口令（必填，无默认值） | `********` |

## 5. 启动

方式一：Tomcat 9

```bash
cp target/campus-errand.war $CATALINA_HOME/webapps/ROOT.war
export DB_PASSWORD=你的口令
$CATALINA_HOME/bin/startup.sh
```

方式二：Docker Compose

```bash
# 需先构建 WAR（Dockerfile 会 COPY target/campus-errand.war）
mvn clean package -DskipTests
export DB_PASSWORD=你的口令
docker compose up -d --build
docker compose ps      # 等待 errand-mysql 变为 healthy
```

GitHub Actions 的 `javaee8-docker` 作业会实际执行上述 Compose 启动，并请求 `/health` 与 `/auth/login` 验证运行态；停止并清理数据卷可执行 `docker compose down -v`。

## 6. 验证

- 登录页：`http://<服务器IP>:8080/auth/login`
- 健康检查：`http://<服务器IP>:8080/health`，返回 Spring Boot Actuator 风格结构：`{"status":"UP","components":{"db":{"status":"UP","details":{"database":"MySQL","validation":"Connection.isValid(2)"}}}}`
- 演示链路：stu001 发布任务 → runner001 接单 → 开始配送 → 标记送达 → stu001 确认完成 → 互评

一键验证：`bash scripts/verify.sh http://127.0.0.1:8080`

## 7. 常见问题

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| 8080 被占用 | 已有 Tomcat 或旧容器 | 改端口或停旧进程 |
| Public Key Retrieval is not allowed | JDBC URL 缺参数 | URL 加 `allowPublicKeyRetrieval=true&useSSL=false` |
| Communications link failure | MySQL 未就绪 | 等 healthy 后重启 app 容器 |
| 404 找不到 /task/list | war 名与上下文不一致 | war 复制为 ROOT.war |
| 页面中文乱码 | 字符集配置 | 检查 utf8mb4 与 TZ |
| 登录提示用户名或密码错误 | 首次启动未写入账号 | 确认数据库可连后重启应用 |
| 提示“数据库密码未配置” | 未设置 DB_PASSWORD | `export DB_PASSWORD=你的口令` 后重启 |
