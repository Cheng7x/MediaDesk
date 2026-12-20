# 当前交接

更新日期：2026-12-20（Asia/Singapore）

## 当前阶段

- M0-1 已交付。M0 的 `Asset`/`AssetVersion` 契约、存储/环境短验证与整体验收仍待完成，M1 身份认证处于本地前置实践阶段。
- local 已实现会话登录、退出与认证异常处理。Flyway 身份三表 V1 已提交，尚缺新库迁移和重启验证。

## 工程事实与证据

| 事项 | 当前证据 |
| --- | --- |
| 目录与依赖 | 单一 Maven 模块 `backend`，按 `auth`、`user`、`diagnostics`、`ping` 分包。`backend/pom.xml` 配置 Java 25、Spring Boot `4.1.1`、MyBatis Starter `4.1.0`、MySQL Connector/J（runtime）、Spring Security 及 `spring-boot-starter-webmvc-test`。 |
| 数据库与配置 | `application.properties` 绑定 `127.0.0.1:8081`，数据源指向隔离库 `mediadesk_lab_20261020`，`spring.sql.init.mode=never`。12 月 1 日握手与此前 IDE 连接输出显示本机 MySQL 8.0.46；12 月 3 日用户反馈 IDEA local 配置跑通数据库诊断与练习账号登录。`6871a82` 引入 Flyway starter、MySQL 支持和 [V1](backend/src/main/resources/db/migration/V1__init_identity.sql)。启动验证前先覆盖数据源指向全新隔离库，详见 [开发规则](docs/DEVELOPMENT.md#2-sql数据与迁移)。 |
| 源码与 API（local） | `/api/ping`、local 的 `/api/dev/database`（`SELECT 1`）、`/error` 与 `GET /api/auth/csrf`（返回 `headerName`、`token` + `no-store`）公开；`/api/me`、local 的 `/dev/me` 需认证。`LocalSecurityConfig` 配置 `POST /api/auth/login`（`account` 字段，成功 `204` + `no-store`；`ApiLoginFailureHandler` 对 `AuthenticationServiceException` 返回 `500/INTERNAL_ERROR`，其余认证异常返回 `401/BAD_CREDENTIALS`），并用 `OrRequestMatcher` 将 `POST /api/auth/logout`（`204` + `no-store`）与 `POST /logout`（重定向 `/login?logout`）交给同一注销流程；`ApiAuthenticationEntryPoint` 为 `/api/**` 返回 JSON `401/AUTH_REQUIRED`，`ApiAccessDeniedHandler` 对安全链返回 JSON `403`（`CSRF_REJECTED`/`FORBIDDEN`，未限定 `/api/**`）。`LocalSecurityConfig` 第 78 行保留了一处旧的跳转注释。 |
| 历史实测证据 | 12 月 1 日临时 local 进程 HTTP 实测覆盖 `/api/ping` 200、匿名 `/api/me` 401、`/dev/me` 按 `Accept` 响应、缺 CSRF 的 `POST /login` 与 `POST /logout` 403。12 月 3 日用户反馈跑通原表单登录、`/api/me`、刷新保持与退出。12 月 6 日用户反馈跑通 `GET /api/auth/csrf`、`POST /api/auth/login`（缺令牌 403、错密码 401、对密码 204 及随后 `/api/me` 200）与原 `/logout` 对照。 |
| 未验证范围 | `dd20869` 新增的 `POST /api/auth/logout`（缺/带 CSRF 令牌、退出后 `/api/me` 401 及旧 `POST /logout` 跳转）与 `ApiLoginFailureHandler` 的 `500/INTERNAL_ERROR` 分支尚无运行验证记录；`FORBIDDEN` 业务越权随空间/资源入口出现后再测。 |
| 12 月 18 日构建与测试 | 在 `backend` 目录使用 Java `25.0.3` 与缓存 Maven `3.10.0` 执行 `mvn.cmd -o verify`（`cmd.exe` 非沙箱；受限沙箱无法初始化 PowerShell 注册表）通过，编译 19 个主源码和 1 个测试目录演示源码并完成 JAR 重打包。自动化测试用例数为 0，`PasswordHashDemo` 仅编译未运行且不进入应用 JAR。 |
| 12 月 20 日归档核对 | 现有 backend/target 应用 JAR 未包含 Flyway 依赖和 V1 脚本，12 月 18 日的构建记录不能证明迁移已打包或执行。 |
| 阶段范围 | 正式会话契约、首批账号来源待确定。空间与成员已有表结构和接口草案，业务接口、前端及上传/媒体处理尚未实现。见 [PRODUCT 4.1](docs/PRODUCT.md#41-当前实践到首个业务闭环)。 |

## 一个接续点

**在全新隔离库上验证当前后端构建与 V1 迁移。** 先确认新包包含 Flyway 和 V1，再核对首次启动的迁移历史、三表约束与重启结果。V1 不创建账号，后续用隔离练习账号补验 [登录异常与退出](docs/DEVELOPMENT.md#36-会话-api-实践提交登录)。
