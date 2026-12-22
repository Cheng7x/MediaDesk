# MediaDesk

面向课程小组与小型内容团队的媒体审阅与交付平台。目标流程是上传素材、生成预览、时间点批注、上传新版本、审核与限时交付。

## 当前能做什么

本地后端使用 Spring Boot、Spring Security、MyBatis 和 MySQL。会话登录、身份恢复与退出已有本地验证记录。Flyway V1–V3 已有隔离库实践记录。

[空间接口](backend/src/main/java/cheng7/mediadesk/workspace/WorkspaceController.java)已支持创建和分页查询。创建空间时在同一事务内写入 Owner，列表按当前登录用户的成员关系过滤。双账号 HTTP 联调和浏览器页面仍待验证或实现，详见 [当前进度与证据](HANDOFF.md)。

## 下一段演示

先用两个浏览器会话验证“我的空间”。A 创建活动宣传空间后刷新，仍是 Owner。B 未加入时看不到它。随后接入邀请，让 B 加入并验证移除后失去访问权限。

后续以同一段宣传片贯穿上传、预览、审阅和交付。下图是[开发计划](docs/PRODUCT.md#42-用同一段宣传片演示各阶段)，上传及后续环节尚未实现。

```mermaid
flowchart LR
    A[空间与成员] --> B[私有上传 V1]
    B --> C[生成预览]
    C --> D[在 V1 的第 12 秒批注]
    D --> E[提交并审核 V2]
    E --> F[限时分享已通过的 V2]
```

## 文档入口

| 文件 | 用途 |
| --- | --- |
| [AGENTS.md](AGENTS.md) | AI 开工入口、必须遵守的边界与工作顺序 |
| [HANDOFF.md](HANDOFF.md) | 当前状态、证据与一个接续点 |
| [产品与阶段](docs/PRODUCT.md) | 场景、范围、权限、M0–M7 的进入与退出条件 |
| [架构与不变量](docs/ARCHITECTURE.md) | 状态归属、事务、上传、恢复、鉴权及扩展边界 |
| [开发规则与命令](docs/DEVELOPMENT.md) | API、编码、依赖、配置、已验证命令与部署规则 |
| [质量与证据](docs/QUALITY.md) | 完成定义、测试矩阵、故障实验与真实性要求 |
| [学习协作](docs/LEARNING.md) | 核心能力、AI 分工、学习停止线和节奏 |
| [设计决策](docs/decisions/README.md) | 重要取舍、变更流程与 ADR 模板 |

新对话先读 AGENTS 与 HANDOFF，再按任务读取相应文档。日常只更新受影响的规则与状态，无需每次通读或重写全部文件。

## 开始开发

后端构建、启动命令和验证边界见 [DEVELOPMENT 6](docs/DEVELOPMENT.md#6-已验证命令登记)。当前以本地任务分支开发、验证后直接合入 main 为主，具体流程见 DEVELOPMENT 6.3，接续点见 HANDOFF；其余组件仍按阶段引入。

**启动前先核对数据源。** 默认配置仍指向手工建表的实验库。验证 Flyway 时请按 [开发规则](docs/DEVELOPMENT.md#2-sql数据与迁移) 切换到全新隔离库。

本地应用使用 127.0.0.1:18081。local profile、数据库环境变量及登录练习见 DEVELOPMENT 6.4，身份响应契约见 DEVELOPMENT 3.4。从已有接口到最小页面的步骤见  [PRODUCT 4.1](docs/PRODUCT.md#41-当前实践到首个业务闭环)。默认由用户亲手编码，AI 提供讲解、评审和文档维护；明确的实现请求按该次授权执行。

## 来源与成果

开发基线来自用户确认的《MediaDesk 项目规划与实施安排》v1.0（2026-10-18），推导和约束取舍见 [ADR-0001](docs/decisions/0001-project-governance.md)。产品体验参考 Frame.io，后台媒体处理思路参考 PeerTube；当前没有采用它们的代码底座。

从 [EchoFrame 的早期弹幕链路](https://github.com/Hanaroku152/EchoFrame/blob/4b7115554303ea6bcbc740a5a01abefec846875c/src/main/java/com/orangecode/tianmu/consumer/RocketMQConsumer.java#L38-L54)、[后续上传竞争测试](https://github.com/Hanaroku152/EchoFrame/blob/7553b0c1294e68cf2fa5e96f2fbe606f61a458a0/src/test/java/com/orangecode/tianmu/application/UploadSessionsTest.java#L50-L79)和[分档压测记录](https://github.com/Hanaroku152/EchoFrame/commit/10ebf74d95e0f3b9f0be7573bc7a93e49e9319a9)借鉴三种做法。沿一条用户操作讲清数据流，用可控的执行顺序复现并发冲突，记录系统开始变慢或失败的负载。实验与数据以 MediaDesk 自身验证为准。

后续采用第三方代码、组件或媒体样例时记录来源、许可证与实际修改范围。运行结果、性能数据、演示与个人贡献只按已有证据表述。
