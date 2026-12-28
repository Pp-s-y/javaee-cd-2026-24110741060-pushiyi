# 校园二手教材交易系统 CampusText

> 《Java EE 及高级开发课程设计》仓库 · 二手交易平台（电子商务与在线交易类选题）

| 项 | 内容 |
| --- | --- |
| 课程 | Java EE 及高级开发课程设计 |
| 选题 | 二手交易平台（校园二手教材交易系统 CampusText） |
| 抽题编号 | 无 |
| 学号 / 姓名 | 24110741060 / 蒲诗移 |
| 仓库 | `javaee-cd-2026-24110741060-pushiyi`（public） |

CampusText 是一个面向校园的二手教材交易系统：学生/卖家可以发布闲置教材、浏览与检索在售教材、下单购买，卖家确认发货、买家确认收货，完成一整套“发布—浏览—下单—成交”的闭环流程。

## 一、技术栈

| 层次 | 技术 | 版本 |
| --- | --- | --- |
| 语言 | Java（JavaEE 8 规范，`javax.*` 包名） | JDK 11 |
| Web 容器 | Apache Tomcat | 9.0.x（**禁用 Tomcat 10+ / `jakarta.*`**） |
| 表现层 | Servlet + JSP + JSTL + EL | Servlet 4.0 / JSP 2.3 / JSTL 1.2 |
| 持久层 | 原生 JDBC（自封装 `DBUtil` 连接池），无 ORM 框架 | MySQL Connector/J 8.0.33 |
| 数据库 | MySQL | 8.0.x（utf8mb4） |
| 构建 | Maven（`war` 打包） | 3.8+ |

核心设计原则：**分层清晰、纯 JDBC、零框架依赖**，便于对照课程知识点逐层理解 Servlet → Service → DAO 的调用链。

## 二、功能与业务规则

功能：

- 用户登录 / 退出（会话 + 过滤器鉴权）
- 教材发布（卖家）
- 教材列表与关键字检索（书名/作者）
- 教材详情查看
- 下单购买
- 我的订单（待收货 / 已完成 / 已取消）
- 确认收货（订单闭环）
- 健康检查 `/health`

业务规则（`OrderService` 强制约束）：

- **R1**：不能购买自己发布的教材
- **R2**：只有在售（`status=0`）的教材可以下单
- **R3**：一本书只允许一个有效订单（`tb_order.uk_book` 唯一索引 + `SELECT ... FOR UPDATE` 行锁防并发超卖）

## 三、目录结构

```
.
├── README.md                  # 本文件：题目/技术栈/运行/AI声明
├── AI_LOG.md                  # AI 协作记录
├── DEPLOY.md                  # 部署说明（从零可复现）
├── .gitignore
├── pom.xml                    # Maven 构建（war 打包）
├── db/
│   ├── schema.sql             # 建库 + 建表脚本（可重复执行）
│   └── seed-data.sql          # 初始化演示数据（账号/教材/订单）
├── src/
│   ├── main/java/com/campustext/
│   │   ├── entity/            # 实体：User / Textbook / Order
│   │   ├── dao/               # 数据访问：UserDao / TextbookDao / OrderDao
│   │   ├── service/           # 业务：登录 / 发布 / 下单 / 确认收货（含业务规则）
│   │   ├── util/              # 工具：DBUtil 连接池 / AppConfig 配置
│   │   └── web/               # Servlet / Filter 控制器层
│   ├── main/resources/db.properties   # 数据库配置（可用环境变量覆盖）
│   └── main/webapp/WEB-INF/
│       ├── web.xml
│       └── views/             # JSP 视图（login / book-list / book-detail / book-add / orders）
└── docs/
    ├── 需求/需求规格说明书.md
    ├── 设计/架构设计说明书.md
    ├── 设计/数据库设计说明书.md
    ├── 设计/接口清单.md
    └── 测试/测试用例集.md、测试报告.md
```

## 四、运行步骤（从零复现）

### 1. 准备环境

- JDK 11，`JAVA_HOME` 指向 JDK（不是 JRE）
- Tomcat 9.x
- MySQL 8.x
- Maven 3.8+

### 2. 初始化数据库

```sql
-- 创建应用账号（schema.sql 不含 CREATE USER，需手工执行一次）
CREATE USER 'ct_app'@'localhost' IDENTIFIED BY 'ct_app_2026';
GRANT ALL ON campus_textbook.* TO 'ct_app'@'localhost';
FLUSH PRIVILEGES;
```

```bash
mysql -u root -p < db/schema.sql            # 建库建表（会 DROP 重建，可重复执行）
mysql -u root -p --default-character-set=utf8mb4 < db/seed-data.sql   # 演示数据（必须导入）
```

### 3. 打包部署

```bash
mvn clean package -DskipTests
cp target/campus-textbook.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh    # Windows: startup.bat
```

访问 `http://localhost:8080/campus-textbook/`，健康检查 `http://localhost:8080/campus-textbook/health` 应返回 `{"status":"UP","db":"UP"}`。

### 4. 演示账号

| 账号 | 口令 | 角色 |
| --- | --- | --- |
| `student01` | `123456` | 买家 / 学生 |
| `student02` | `123456` | 买家 / 学生 |
| `seller01` | `123456` | 卖家 |
| `seller02` | `123456` | 卖家 |

数据库连接配置位于 `src/main/resources/db.properties`，支持按 **环境变量 > JVM 参数 > 配置文件 > 默认值** 的优先级覆盖（`DB_URL` / `DB_USER` / `DB_PASSWORD`），真实口令不入库。

## 五、Git 与提交规范

- 分支：`main`（主干，稳定可发布）+ `dev`（集成开发）+ `feature/功能名`
- 功能通过 PR 合入 `dev`，验证后再合入 `main`
- 提交信息格式：`类型(范围): 说明`，类型取 `feat/fix/refactor/docs/test/chore`
- 里程碑标签：`v0.1` 需求冻结、`v0.2` 架构评审、`v0.5` 中期、`v1.0` 答辩

## 六、AI 工具使用声明

本课程为 AI 友好型课程。本项目在开发过程中使用了 AI 辅助工具（豆包 / 豆包办公）进行**需求梳理、架构与数据库设计、代码生成、缺陷定位与调试、文档撰写**。

- AI 仅作为辅助：所有产出均经本人逐项审阅、验证、修改，并保证能够独立复现与讲解。
- 完整 AI 协作过程见根目录 [`AI_LOG.md`](./AI_LOG.md)，记录与实际提交一致。
- 未使用“整包代做 / 伪造提交时序”等被一票否决的方式；本仓库提交历史为真实开发过程的提交记录。
