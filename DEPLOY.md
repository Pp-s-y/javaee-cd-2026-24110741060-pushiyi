# 部署说明（DEPLOY.md）

目标：让另一个人在没有我介入的情况下，从零把这套系统跑起来并能完成一次下单。

## 1. 前置条件

- JDK 11（或 8），`JAVA_HOME` 指向 JDK 而不是 JRE
- Tomcat 9.x（**不要 10 及以上**，10 起包名改为 `jakarta.*`，本项目是 JavaEE 8）
- MySQL 8.x
- 可选：Docker 24+ 与 docker compose v2

## 2. 数据库

```bash
mysql -u root -p -e "CREATE USER 'ct_app'@'localhost' IDENTIFIED BY 'ct_app_2026'; GRANT ALL ON campus_textbook.* TO 'ct_app'@'localhost'; FLUSH PRIVILEGES;"
mysql -u ct_app -p campus_textbook < db/schema.sql
mysql -u ct_app -p --default-character-set=utf8mb4 campus_textbook < db/seed-data.sql
```

`schema.sql` 会 `DROP DATABASE` 重建，重复执行是安全的；`seed-data.sql` 提供 4 个账号、8 本教材、2 笔订单，**必须导入**，否则登录后列表为空，无法演示下单。

## 3. 打包与部署

```bash
export JAVA_HOME=/path/to/jdk-11
mvn clean package -DskipTests
cp target/campus-textbook.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh      # Windows: startup.bat
```

访问 `http://localhost:8080/campus-textbook/`。

## 4. 常见卡点

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| 启动报 `Address already in use: 8080` | 8080 已被别的进程占用（常见是上一次 Tomcat 没关干净） | `netstat -ano | findstr :8080` 找到 PID，结束进程；或改 `conf/server.xml` 的 Connector 端口 |
| 页面 500，日志 `数据库配置缺失` | `DB_URL` / 口令为空 | 设置环境变量 `DB_URL=jdbc:mysql://localhost:3306/campus_textbook?...`、`DB_USER`、`DB_PASSWORD` |
| 登录成功但列表为空 | 只导了结构，没导演示数据 | 重新执行 `db/seed-data.sql` |
| 中文乱码 | 连接串少了 `characterEncoding=utf8` 或客户端没加 `--default-character-set=utf8mb4` | 补参数重导 |
| 下单提示“该教材当前不可下单（已预订）” | 该书已被别人下单，属正常业务规则 | 换一本在售教材 |

## 5. 验证清单

- [ ] `/health` 返回 `{"status":"UP","db":"UP"}`
- [ ] `student01 / 123456` 能登录，列表显示 8 本教材
- [ ] 打开一本在售教材能下单，状态变为“已预订”
- [ ] 用 `seller01` 打开自己发布的教材下单，提示“不能购买自己发布的教材”
- [ ] 订单页能确认收货，教材变“已售出”
