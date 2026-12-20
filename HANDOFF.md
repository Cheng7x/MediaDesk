# 当前交接

更新日期：2026-12-20（Asia/Singapore）

## 当前阶段

- M0-1 已交付。M0 的 `Asset`/`AssetVersion` 契约、存储/环境短验证与整体验收仍待完成，M1 身份认证处于本地前置实践阶段。
- local 已实现会话登录、退出与认证异常处理。用户报告在隔离库 `mediadesk_flyway_lab` 完成 V1，重启后仍仅一条记录，随后完成 V2、V3，验证了创建时间、更新时间及练习账号登录。

## 工程事实与证据

| 事项 | 当前证据 |
| --- | --- |
| 目录与依赖 | 单一 Maven 模块 `backend`，按 `auth`、`user`、`diagnostics`、`ping` 分包。`backend/pom.xml` 配置 Java 25、Spring Boot `4.1.1`、MyBatis Starter `4.1.0`、MySQL Connector/J（runtime）、Spring Security 及 `spring-boot-starter-webmvc-test`。 |
| 数据库与配置 | `application.properties` 绑定 `127.0.0.1:18081`，数据源指向隔离库 `mediadesk_lab_20261020`，`spring.sql.init.mode=never`。12 月 1 日握手与此前 IDE 连接输出显示本机 MySQL 8.0.46；12 月 3 日用户反馈 IDEA local 配置跑通数据库诊断与练习账号登录。`6871a82` 引入 Flyway starter、MySQL 支持和 [V1](backend/src/main/resources/db/migration/V1__init_identity.sql)。本地练习通过 `SPRING_DATASOURCE_URL` 指向 `mediadesk_flyway_lab`，保留原库，详见 [开发规则](docs/DEVELOPMENT.md#2-sql数据与迁移)。 |
| 源码与 API（local） | `/api/ping`、local 的 `/api/dev/database`（`SELECT 1`）、`/error` 与 `GET /api/auth/csrf`（返回 `headerName`、`token` + `no-store`）公开；`/api/me`、local 的 `/dev/me` 需认证。`LocalSecurityConfig` 配置 `POST /api/auth/login`（`account` 字段，成功 `204` + `no-store`；`ApiLoginFailureHandler` 对 `AuthenticationServiceException` 返回 `500/INTERNAL_ERROR`，其余认证异常返回 `401/BAD_CREDENTIALS`），并用 `OrRequestMatcher` 将 `POST /api/auth/logout`（`204` + `no-store`）与 `POST /logout`（重定向 `/login?logout`）交给同一注销流程；`ApiAuthenticationEntryPoint` 为 `/api/**` 返回 JSON `401/AUTH_REQUIRED`，`ApiAccessDeniedHandler` 对安全链返回 JSON `403`（`CSRF_REJECTED`/`FORBIDDEN`，未限定 `/api/**`）。`LocalSecurityConfig` 第 78 行保留了一处旧的跳转注释。 |
| 历史实测证据 | 12 月 1 日临时 local 进程 HTTP 实测覆盖 `/api/ping` 200、匿名 `/api/me` 401、`/dev/me` 按 `Accept` 响应、缺 CSRF 的 `POST /login` 与 `POST /logout` 403。12 月 3 日用户反馈跑通原表单登录、`/api/me`、刷新保持与退出。12 月 6 日用户反馈跑通 `GET /api/auth/csrf`、`POST /api/auth/login`（缺令牌 403、错密码 401、对密码 204 及随后 `/api/me` 200）与原 `/logout` 对照。 |
| 退出验收 | 12 月 20 日在 `127.0.0.1:18081` 用独立 HTTP 会话实测。API 登录后，缺少或传错 CSRF 令牌退出均返回 `403/CSRF_REJECTED`，每次随后查询 `/api/me` 均为 200。有效令牌退出返回 204、空响应体和 `Cache-Control: no-store`。重新登录后，GET 确认页返回 200，提交表单退出返回 302 至 `/login?logout`。两次成功退出后查询身份均返回 `401/AUTH_REQUIRED`。 |
| 登录隔离测试 | 12 月 20 日 [LoginFailureTest](backend/src/test/java/cheng7/mediadesk/auth/LoginFailureTest.java) 两项通过，错密 401、模拟查询故障 500，两者均未建立认证。未连接真实数据库，业务越权随空间入口验证。 |
| 12 月 18 日构建与测试 | 在 `backend` 目录使用 Java `25.0.3` 与缓存 Maven `3.10.0` 执行 `mvn.cmd -o verify`（`cmd.exe` 非沙箱；受限沙箱无法初始化 PowerShell 注册表）通过，编译 19 个主源码和 1 个测试目录演示源码并完成 JAR 重打包。自动化测试用例数为 0，`PasswordHashDemo` 仅编译未运行且不进入应用 JAR。 |
| 归档核对 | 12 月 20 日重新执行 Maven `verify` 通过，确认当时的 JAR 包含 Flyway 12.4.0、MySQL 支持和 V1。未复核后续 V2、V3 的打包结果。 |
| 阶段范围 | 正式会话契约、首批账号来源待确定。空间与成员已有表结构和接口草案，业务接口、前端及上传/媒体处理尚未实现。见 [PRODUCT 4.1](docs/PRODUCT.md#41-当前实践到首个业务闭环)。 |

## 一个接续点

区分浏览器表单导航与 API 登录成功响应，验证表单跳转至 `/api/me` 且普通 API 保持 204。
