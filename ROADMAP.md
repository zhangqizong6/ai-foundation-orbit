# Orbit 开发路线与阶段交接

**当前进度**　P2 已合并，P3 处于原理学习与方案讨论阶段，尚未编码。先理解向量相似度，再评审输入输出和任务拆分。

本页记录已确认的进度和下一步。长期学习目标见[项目背景](ai-chat-init-context.md)，工程约定见 [AGENTS.md](AGENTS.md)，运行方式见 [README](README.md)。代码状态以 main、PR 和对应提交的 CI 为准。若进度落后，先核对差异再续做。

## 当前任务

| 标识与目标 | 进度与依据 | 待确认或未验证 | 下一步与前提 |
| --- | --- | --- | --- |
| P3 起步 · 语义相似度 | [用例与评估设计](docs/learning/context-selection.md)已整理，见下方交接 | 尚无实测，模块与 Provider 待定 | 用相关、干扰和无答案样例讨论排序，再评审契约 |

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
- **规划基线**　[PR #7](https://github.com/zhangqizong6/ai-foundation-orbit/pull/7) 已合并至 `944e889`。Notion「ai-foundation-orbit｜设计理念与知识归纳」承接原理和取舍，工程状态以本页和 GitHub 为准。

## P3 候选任务

先用手算例子理解向量方向、维度和余弦相似度。共同评审模块边界与任务后再编码。下列条目为草案。

1. 领域契约。讨论独立 `ai-embedding`，定义单条、批量、顺序与错误行为。
2. Provider。以 Ollama + BGE-M3 为候选，用离线响应验证映射、乱序和缺项。
3. Spring Boot 装配。验证配置、默认实现与自定义实现的替换。
4. 相似度实验。用固定向量验证计算与排序，覆盖零向量和维度冲突。
5. 真实验证。显式运行候选模型，记录首位命中、错误样例与耗时。服务不可用时保留未验证状态。

本阶段只验证向量化和小样本排序。暂缓 Milvus、自动切分、混合检索与完整 RAG。

## 后续方向

以[项目问答](docs/learning/context-selection.md)贯穿，按实验结果调整顺序，暂不固定阶段编号与工期。

- **上下文工程**。从授权全文输入开始，对照 RAG 与 Agent 按需检索。材料规模与失败样例决定是否引入文档处理、索引和重排。
- **工具与流程**。先验证只读工具和调用边界，再研究 MCP 接入、固定 Workflow 与动态 Agent 的适用条件。
- **产品与评估**。各阶段持续检查答案正确性、引用、无依据时的回答、成本和延迟。根据实际错误决定记忆、可观测性和平台能力的优先级。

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
