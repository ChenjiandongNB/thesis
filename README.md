# 农业合作社产供销一体化管理系统

本项目是本科毕业设计，面向种植类农业合作社，计划将种植计划、农资采购与领用、采收质检、批次库存、销售配送和收付款记录关联起来。

换电脑后先读 [开发进度与下一步](PROGRESS.md) 和 [协作约定](AGENTS.md)。当前后端使用 Java 17、Spring Boot 4.2.0 和 Maven，后续按业务需要接入 MyBatis-Plus、MySQL、Flyway 和 Vue 3。

## 本地启动后端

1. 在 IDEA 中打开 [backend/pom.xml](backend/pom.xml) 作为 Maven 工程，选择 JDK 17，等待依赖加载。当前阶段无需数据库。
2. 在 Maven 工具窗口运行 `Lifecycle → test`，然后运行 [BackendApplication](backend/src/main/java/com/thesis/agricoop/BackendApplication.java) 的 `main` 方法。
3. 打开 [健康检查](http://localhost:8080/actuator/health)。响应中 `status` 为 `UP` 表示应用健康。端口有调整时，以启动日志为准。

本机 IDEA 2024.3.3 使用内置 Maven 3.9.9 已通过测试。项目 Wrapper 指定 Maven 3.10.3。若旧版 IDEA 导入时提示 `ArtifactHandlerManager`，在当前项目的 Maven 设置中选择「已捆绑 (Maven 3)」并重新加载。这个设置只影响本机 IDEA，命令行 Wrapper 仍按项目配置运行。
