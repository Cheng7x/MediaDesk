# 当前交接

更新日期：2026-12-22（Asia/Singapore）

## 当前阶段

- M0-1 已交付。M0 尚缺素材与版本契约、存储和环境短验证及整体验收。M1 已有本地身份与空间 API 前置实践，未完成两人协作验收。
- 当前代码基线 `99f13d0`。按 [近期计划](docs/PRODUCT.md#41-当前实践到首个业务闭环)先验证空间接口，再接最小页面。正式账号来源与会话契约仍待确定，邀请、成员管理页面及媒体流程尚未实现。

## 工程事实与证据

| 事项 | 当前证据 |
| --- | --- |
| 目录与依赖 | 单一 Maven 模块 `backend`，按 `auth`、`user`、`workspace`、`common`、`exception`、`diagnostics`、`ping` 分包。`backend/pom.xml` 配置 Java 25、Spring Boot `4.1.1`、MyBatis Starter `4.1.0`、MySQL Connector/J（runtime）、Spring Security 及 `spring-boot-starter-webmvc-test`。 |
| 数据库与配置 | `application.properties` 绑定 `127.0.0.1:18081`，数据源指向隔离库 `mediadesk_lab_20261020`，`spring.sql.init.mode=never`。12 月 1 日握手与此前 IDE 连接输出显示本机 MySQL 8.0.46；12 月 3 日用户反馈 IDEA local 配置跑通数据库诊断与练习账号登录。`6871a82` 引入 Flyway starter、MySQL 支持和 [V1](backend/src/main/resources/db/migration/V1__init_identity.sql)。本地练习通过 `SPRING_DATASOURCE_URL` 指向 `mediadesk_flyway_lab`，保留原库，详见 [开发规则](docs/DEVELOPMENT.md#2-sql数据与迁移)。 |
| 身份与请求 | local 的 [安全链](backend/src/main/java/cheng7/mediadesk/auth/LocalSecurityConfig.java)保留 CSRF。登录成功时，浏览器导航请求跳转至 `/api/me`，其他请求返回 204。两条分支在当前提交的联合验证待补。[请求过滤器](backend/src/main/java/cheng7/mediadesk/common/RequestIdFilter.java)设置响应头和 MDC，安全处理器与 MVC 异常处理器读取 requestId。当前版本各错误路径尚未完整复测。 |
| 空间创建与查询 | [Controller](backend/src/main/java/cheng7/mediadesk/workspace/WorkspaceController.java) 已有 POST 和 GET `/api/workspaces`。[Service](backend/src/main/java/cheng7/mediadesk/workspace/WorkspaceService.java) 在同一事务创建空间与 Owner，列表按成员关系查询并多取一行判断 hasNext。此前隔离 MySQL 人工实验记录了第二次写入触发外键错误 1452、同线程回滚与表行数不变。尚无空间自动回归或当前提交完整双账号 HTTP 验收记录。 |
| 历史实测证据 | 12 月 1 日临时 local 进程 HTTP 实测覆盖 `/api/ping` 200、匿名 `/api/me` 401、`/dev/me` 按 `Accept` 响应、缺 CSRF 的 `POST /login` 与 `POST /logout` 403。12 月 3 日用户反馈跑通原表单登录、`/api/me`、刷新保持与退出。12 月 6 日用户反馈跑通 `GET /api/auth/csrf`、`POST /api/auth/login`（缺令牌 403、错密码 401、对密码 204 及随后 `/api/me` 200）与原 `/logout` 对照。 |
| 退出验收 | 12 月 20 日在 `127.0.0.1:18081` 用独立 HTTP 会话实测。API 登录后，缺少或传错 CSRF 令牌退出均返回 `403/CSRF_REJECTED`，每次随后查询 `/api/me` 均为 200。有效令牌退出返回 204、空响应体和 `Cache-Control: no-store`。重新登录后，GET 确认页返回 200，提交表单退出返回 302 至 `/login?logout`。两次成功退出后查询身份均返回 `401/AUTH_REQUIRED`。 |
| 登录隔离测试 | 12 月 20 日 [LoginFailureTest](backend/src/test/java/cheng7/mediadesk/auth/LoginFailureTest.java) 两项通过，错密 401、模拟查询故障 500，两者均未建立认证。未连接真实数据库，业务越权随空间入口验证。 |
| 12 月 18 日构建与测试 | 在 `backend` 目录使用 Java `25.0.3` 与缓存 Maven `3.10.0` 执行 `mvn.cmd -o verify`（`cmd.exe` 非沙箱；受限沙箱无法初始化 PowerShell 注册表）通过，编译 19 个主源码和 1 个测试目录演示源码并完成 JAR 重打包。自动化测试用例数为 0，`PasswordHashDemo` 仅编译未运行且不进入应用 JAR。 |
| 归档核对 | 12 月 20 日重新执行 Maven `verify` 通过，确认当时的 JAR 包含 Flyway 12.4.0、MySQL 支持和 V1。未复核后续 V2、V3 的打包结果。 |
| 验证边界 | 上述构建、HTTP 和数据库实验来自历史记录。12 月 22 日仅核对代码与文档，未重跑。T01–T12 见[质量矩阵](docs/QUALITY.md#3-核心验证矩阵)。 |

## 一个接续点

用两个独立会话在隔离库验证 [空间创建与分页](docs/PRODUCT.md#41-当前实践到首个业务闭环)第一步。检查各自的空间 ID、Owner、分页边界和对未授权参数的拒绝。
