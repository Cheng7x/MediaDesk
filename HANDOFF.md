# 当前交接

更新日期：2026-12-18（Asia/Singapore）

## 当前阶段

- M0-1 已交付。M0 的 `Asset`/`AssetVersion` 契约、存储/环境短验证与整体验收仍待完成，M1 身份认证处于本地前置实践阶段。
- `dd20869` 已补齐 local 的 `POST /api/auth/logout` 与 `ApiLoginFailureHandler` 的 `500` 分支；这两项新增行为尚待运行验证，工作区文档也仍停留在 12 月 6 日的待实现描述。

## 工程事实与证据

| 事项 | 当前证据 |
| --- | --- |
| Git 与工作区 | 本地 `main` HEAD 为 `dd20869`（`feat(auth): add local session login and logout APIs`，2026-12-16），领先 `origin/main` 1 个提交。工作区保留未提交的文档修改（`AGENTS.md`、`HANDOFF.md`、`README.md`、`docs/` 规范及 SQL 草案）与未跟踪的 `docs/LEARNING_LOG.md`、`docs/LEARNING_MAP.md`（与 `AGENTS.md` 中 `docs/learning/` 路径尚未对齐）。 |
| 目录与依赖 | 单一 Maven 模块 `backend`，按 `auth`、`user`、`diagnostics`、`ping` 分包。`backend/pom.xml` 配置 Java 25、Spring Boot `4.1.1`、MyBatis Starter `4.1.0`、MySQL Connector/J（runtime）、Spring Security 及 `spring-boot-starter-webmvc-test`。 |
| 数据库与配置 | `application.properties` 绑定 `127.0.0.1:8081`，数据源指向隔离库 `mediadesk_lab_20261020`，`spring.sql.init.mode=never`。12 月 1 日握手与此前 IDE 连接输出显示本机 MySQL 8.0.46；12 月 3 日用户反馈 IDEA local 配置跑通数据库诊断与练习账号登录。仓库有 `users`、`workspaces`、`memberships` 建表草案，尚无 Flyway 迁移。 |
| 源码与 API（local） | `/api/ping`、local 的 `/api/dev/database`（`SELECT 1`）、`/error` 与 `GET /api/auth/csrf`（返回 `headerName`、`token` + `no-store`）公开；`/api/me`、local 的 `/dev/me` 需认证。`LocalSecurityConfig` 配置 `POST /api/auth/login`（`account` 字段，成功 `204` + `no-store`；`ApiLoginFailureHandler` 对 `AuthenticationServiceException` 返回 `500/INTERNAL_ERROR`，其余认证异常返回 `401/BAD_CREDENTIALS`），并用 `OrRequestMatcher` 将 `POST /api/auth/logout`（`204` + `no-store`）与 `POST /logout`（重定向 `/login?logout`）交给同一注销流程；`ApiAuthenticationEntryPoint` 为 `/api/**` 返回 JSON `401/AUTH_REQUIRED`，`ApiAccessDeniedHandler` 对安全链返回 JSON `403`（`CSRF_REJECTED`/`FORBIDDEN`，未限定 `/api/**`）。`LocalSecurityConfig` 第 78 行保留了一处旧的跳转注释。 |
| 历史实测证据 | 12 月 1 日临时 local 进程 HTTP 实测覆盖 `/api/ping` 200、匿名 `/api/me` 401、`/dev/me` 按 `Accept` 响应、缺 CSRF 的 `POST /login` 与 `POST /logout` 403。12 月 3 日用户反馈跑通原表单登录、`/api/me`、刷新保持与退出。12 月 6 日用户反馈跑通 `GET /api/auth/csrf`、`POST /api/auth/login`（缺令牌 403、错密码 401、对密码 204 及随后 `/api/me` 200）与原 `/logout` 对照。 |
| 未验证范围 | `dd20869` 新增的 `POST /api/auth/logout`（缺/带 CSRF 令牌、退出后 `/api/me` 401 及旧 `POST /logout` 跳转）与 `ApiLoginFailureHandler` 的 `500/INTERNAL_ERROR` 分支尚无运行验证记录；`FORBIDDEN` 业务越权随空间/资源入口出现后再测。 |
| 12 月 18 日构建与测试 | 在 `backend` 目录使用 Java `25.0.3` 与缓存 Maven `3.10.0` 执行 `mvn.cmd -o verify`（`cmd.exe` 非沙箱；受限沙箱无法初始化 PowerShell 注册表）通过，编译 19 个主源码和 1 个测试目录演示源码并完成 JAR 重打包。自动化测试用例数为 0，`PasswordHashDemo` 仅编译未运行且不进入应用 JAR。 |
| 阶段范围 | 空间与成员已有契约基线，但正式会话契约收口、Flyway 迁移、空间/成员业务、前端及上传/媒体处理均未实现。推进顺序见 [PRODUCT 4.1](docs/PRODUCT.md#41-当前实践到首个业务闭环)。 |

## 一个接续点

**验证 `dd20869` 新增的 `POST /api/auth/logout` 与登录异常 `500` 分支，再同步文档并进入身份收口与 Flyway 迁移。** 依次核对 API 登录、缺令牌退出 `403` 且 `/api/me` 仍有效、取新令牌后 `POST /api/auth/logout` 返回 `204` 且 `/api/me` 回到 `401`、旧 `POST /logout` 跳转 `/login?logout`，以及认证服务异常 `500/INTERNAL_ERROR` 分支（验收标准见 [DEVELOPMENT 3.6–3.7](docs/DEVELOPMENT.md#36-会话-api-实践提交登录)）。
