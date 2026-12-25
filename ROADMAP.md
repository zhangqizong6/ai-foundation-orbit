# Orbit 开发路线与阶段交接

**当前进度**　P2 已合并，P3 待设计。下一步先讨论 Embedding 的输入、输出和验收用例，再确定模块边界与开发任务。

本页记录已确认的进度和下一步。长期学习目标见[项目背景](ai-chat-init-context.md)，工程约定见 [AGENTS.md](AGENTS.md)，运行方式见 [README](README.md)。代码状态以 main、PR 和对应提交的 CI 为准。若进度落后，先核对差异再续做。

## 当前任务

| 标识与目标 | 进度与依据 | 待确认或未验证 | 下一步与前提 |
| --- | --- | --- | --- |
| P3 起步 · 明确文本向量化用例 | 待设计，见下方 P2 → P3 交接 | 模块边界、批次顺序和维度校验方案待讨论 | 用两段文本演示输入输出，评审契约后拆分子任务 |

每个已确认的子任务单独一行，随实现或设计 PR 一起更新。记录可复核的交付内容和测试入口，阶段收尾时把摘要及 PR 链接归入阶段记录。

**如何读进度**　分支上的交付记录表示该 PR 拟交付的结果，只有对应变更进入 main 才算已交付。审查中、合并与 CI 状态查 GitHub，避免为更新状态反复提交。阻塞时写明原因和恢复条件。接续时若记录与实际不符，在下一次相关变更中纠正。

## 阶段记录

| 阶段 | 状态 | 交付与依据 |
| --- | --- | --- |
| P0 工程治理 | 完成 | JDK 8、Spring Boot 2.7.18、Maven 验证与仓库协作规范 |
| P1 架构审查 | 完成 | 识别自动装配、消息映射和上下文共享问题，形成 P2 任务 |
| P2 LLM 基础能力 | 已合并 | [自动装配](https://github.com/zhangqizong6/ai-foundation-orbit/pull/1)、[离线测试](https://github.com/zhangqizong6/ai-foundation-orbit/pull/2)、[异常](https://github.com/zhangqizong6/ai-foundation-orbit/pull/3)、[协议映射](https://github.com/zhangqizong6/ai-foundation-orbit/pull/4)、[请求快照](https://github.com/zhangqizong6/ai-foundation-orbit/pull/5)、[多服务路由](https://github.com/zhangqizong6/ai-foundation-orbit/pull/6) |
| P3 Embedding | 待设计 | 先评审文本向量化契约，再编码 |

## P2 → P3 交接

- 2026-12-25 核对。起点为 [P2 收尾版本](https://github.com/zhangqizong6/ai-foundation-orbit/tree/1785f2d927e2be73e3769c2dc07bab19e7cd0aed)。[PR #6 验证](https://github.com/zhangqizong6/ai-foundation-orbit/actions/runs/51713392811) 通过 37 项，跳过 1 项真实模型测试。未验证实际服务的连通性和凭据。
- 保留 ai-core 的通用领域概念。ai-llm 负责聊天，Provider 处理厂商协议。参阅[架构决策](docs/adr/)。Embedding 是否需要新模块、哪些能力复用，留待评审。
- **首个用例**　传入两段文本，调用方能准确取回每一段对应的向量。先用离线数据演示，再讨论接入模型。
- **建议验收**　单条与批量结果一致。用乱序响应检查输入对应关系，用重复文本检查位置保留。讨论空输入、缺失结果、维度不一致时的错误行为。明确哪些维度由配置指定，哪些由服务返回。
- **待决定**　输入输出类型、首个 Provider、错误契约和任务拆分。先不引入向量存储、文档切分或检索依赖。

## 后续方向

按[长期学习路线](ai-chat-init-context.md)逐步讨论，暂不固定阶段编号与工期。

1. 文档处理、向量存储、知识库与 RAG。
2. Prompt 与上下文、工具调用、记忆、Agent 与 Workflow。
3. 模型网关、评估、可观测性、安全与平台架构。

## 协作与收尾

每个独立任务从最新 main 开分支，经 PR、CI、人工 Review 后确认合并。默认采用 Squash and merge。有依赖的任务等前置 PR 合并再开工。

1. 核对阶段 PR、合并提交、CI 结果及未验证项。区分 PR 验证与合并后验证。
2. 在阶段聊天简述改动、调用链、关键取舍和遗留问题。
3. 更新既有 Notion 项目笔记，沉淀原理、示例和复盘。无访问权限时标注待同步。
4. 通过 PR 更新本页，给出可直接用于新聊天的交接摘要。若总规划聊天需要留档，提供可粘贴版本，注明未同步项。

每次交接保留以下字段，替换顶部进度及当前交接段，旧版本可从 Git 历史回看。

- 阶段与状态、核对日期、基线提交
- 已交付 PR、测试结果、未验证项
- 已定边界与关键决策、待确认问题
- 下一步用例、验收条件与暂缓范围
- Notion 同步情况
