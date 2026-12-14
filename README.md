# 农业合作社产供销一体化管理系统

本项目是本科毕业设计，面向种植类农业合作社，计划将种植计划、农资采购与领用、采收质检、批次库存、销售配送和收付款记录关联起来。

换电脑后先读 [开发进度与下一步](PROGRESS.md) 和 [协作约定](AGENTS.md)。当前后端使用 Java 17、Spring Boot 4.2.0、Maven、MyBatis-Plus、MySQL 和 Flyway。

## 本地启动后端

1. 在 IDEA 中打开 [backend/pom.xml](backend/pom.xml) 作为 Maven 工程，选择 JDK 17。准备个人 MySQL 8.0.16 或更高版本、毕设专用库 `agri_coop` 和有该库建表、读写权限的本机账号。
2. 给应用和 Maven 测试进程都设置环境变量 `DB_USERNAME`、`DB_PASSWORD`。MySQL 默认使用本机 3306 端口，其他端口用 `DB_PORT` 指定，例如 `3307`。本机密码只保存在本机。
3. 首次连接空库时，启动应用或运行上下文测试都会执行 [V1 建表脚本](backend/src/main/resources/db/migration/V1__create_production_tables.sql)。已有手建表的库按下方说明先核对基线。
4. 运行 Maven 的 `Lifecycle → test`，再启动 [BackendApplication](backend/src/main/java/com/thesis/agricoop/BackendApplication.java)。打开 [健康检查](http://localhost:8081/actuator/health) 确认 `status` 为 `UP`，访问 [社员列表](http://localhost:8081/api/members)，空表应返回 `[]`。

### 首次接入已有手建表的毕设库

先确认目标库。已有 `flyway_schema_history` 时检查版本、脚本、校验和及执行结果，按已有历史继续迁移。遇到版本冲突、校验和不符或结构来源不明时停止。

仅当库中还没有迁移历史，且三张手建表的 `SHOW CREATE TABLE` 与 V1 在空库生成的结构一致时，才适合把现有结构登记为版本 1。经确认后，首次启动应用时临时添加程序实参 `--spring.flyway.baseline-on-migrate=true --spring.flyway.baseline-version=1`。核对历史表的版本 1 为 `BASELINE`、`success=1` 后，移除这两个参数并重启。基线记录的校验和为空，空库实际执行 V1 时记录类型为 `SQL`。后续结构调整使用更高版本的新脚本。

本机 IDEA 2024.3.3 使用内置 Maven 3.9.9 已通过测试。项目 Wrapper 指定 Maven 3.10.3。若旧版 IDEA 导入时提示 `ArtifactHandlerManager`，在当前项目的 Maven 设置中选择「已捆绑 (Maven 3)」并重新加载。这个设置只影响本机 IDEA，命令行 Wrapper 仍按项目配置运行。
