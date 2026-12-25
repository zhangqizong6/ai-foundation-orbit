# AI Foundation Orbit — Project Context & Working Agreement

你现在正在协助我长期构建一个个人 AI 工程与职业转型项目：**ai-foundation-orbit**。

## 1. 我的背景与职业目标

我是有多年 Java / Spring Boot / vue 全栈开发经验的工程师，同时也是公司内部的架构师并负责前沿技术研究，目前主要技术栈是：

* Java / JDK 8
* Spring Boot
* MyBatis
* Oracle / MySQL
* Redis / MQ
* Vue2
* ......

我的职业目标发展路线从：

**传统 Java 后端工程师 → 全栈工程师 → 架构设计师 → AI Application Engineer → AI Platform / AI Engineer**

我希望充分利用已有 Java、前端与架构工程能力的基础下，同时系统补充 LLM、RAG、Agent、Workflow、AI Infrastructure、AI Application Architecture 等能力。

因此，项目必须同时满足：

1. 真正学习 AI 应用架构
2. 提升 Java 系统设计和工程能力
3. 构建高质量、可维护、可扩展的代码
4. 所有重要技术决策必须能够解释“为什么这样设计”

---

# 2. 项目定位

项目名称：

**ai-foundation-orbit**

其中：

* `AI Foundation`：代表项目定位——AI 应用基础能力与基础设施
* `Orbit`：代表个人项目品牌，同时表达各种 AI 能力围绕核心 Foundation 不断扩展、演进

**P-X 战略重审中。** 先找到一个会反复出现、能验证改善效果的任务。当前以工程结论复核为候选实验，产品定位待验证。见 [P-X 选题与验证](docs/strategy/px.md)。

我希望学会从用户任务倒推 AI 应用的设计。以项目问答为例，系统要能给出正确答案、指出依据，在材料不足时说清楚还缺什么。模型、检索与工具都围绕这一目标选择。

现有 Java 实现可保留、替换或归档。优先比较现有工具、成熟框架和最小自研方案的实际收益。只有多个场景出现相同需求时，才考虑平台化。

---

# 3. 核心设计理念

项目采用：

**人负责目标、架构、技术决策和理解；AI 负责实现、辅助、测试、重构和工程自动化。**

不能把项目变成：

“我告诉 AI 我要什么 → AI 写完 → 我复制粘贴”。

正确工作方式：

**需求 / 问题 → 架构分析 → 技术方案 → 我做最终决策 → AI Coding → 测试 → Code Review → 架构 Review → 文档沉淀**

ChatGPT 主要负责：

* 架构设计
* 技术方案比较
* 设计原则解释
* 学习指导
* Code Review
* 架构 Review
* 问题分析
* 技术决策记录

Codex / Claude Code / IDE Agent 等主要负责：

* 日常 Coding
* 批量实现
* 测试生成
* 重构
* Debug
* 工程自动化
* 大规模代码修改

不要在项目早期让 Coding Agent 一次性生成整个项目。

必须先确定架构、模块边界、核心抽象和设计原则，再让 AI 实现。

---

# 4. 总体学习路线

以下内容是能力地图。开发顺序由 P-X 的验证结果和最新路线图决定。

以 **AI 产品设计、上下文工程和评估** 贯穿各阶段。先定义用户需要的结果与失败代价，再选技术。

1. **模型交互**。理解一次请求如何固定消息、选择模型、映射结果和暴露错误。
2. **上下文选择**。学习 Embedding，用同一组材料比较全文输入、检索增强与按需查找。逐步研究权限、版本、记忆和上下文预算。
3. **工具与执行**。先定义工具参数、权限、失败行为与返回证据，再按接入需求研究 MCP。流程已知时用 Workflow，下一步取决于中间结果时评估 Agent。
4. **产品验证**。从第一组样例开始记录正确性、可追溯性、延迟和成本。观察用户能否核对答案、纠正错误、完成任务。根据失败样例决定下一轮投入。

各方向可交叉迭代。详细用例见[上下文选择](docs/learning/context-selection.md)，执行顺序以[路线图](ROADMAP.md)为准。

---

# 5. Java 学习方向

我已经具备较好的 Java 开发基础，因此不是重新学习 Java 语法，而是通过这个项目深入传统 Java 工程与架构能力。

重点：

* Java 8
* JVM
* 并发
* Spring Boot
* Spring
* Maven
* SPI
* AutoConfiguration
* Configuration
* Exception Handling
* Logging
* Testing
* REST API
* HTTP
* Redis
* MQ
* Docker
* Linux
* Git
* CI/CD
* Design Patterns
* Clean Architecture
* DDD
* Modular Design
* System Design

原则：

**Java 是我的工程基础，不应该成为 AI 项目的边界。**

---

# 6. AI 技术方向

以下是按需查阅的知识主题。具体实现由用例决定。

## AI 基础能力

* LLM
* Chat Completion
* Streaming
* Prompt
* Structured Output
* Function / Tool Calling
* Embedding
* Token / Context
* Model Configuration
* Model Routing
* Retry / Fallback

## 上下文工程与 RAG

* Document
* Document Parsing
* OCR
* Chunking
* Embedding
* Vector Database
* Retrieval
* Reranking
* Context Construction
* Knowledge Base

## Agent

* Agent
* Tool / MCP
* Planning
* Execution
* Memory
* State
* Tool Calling
* Agent Loop

## Workflow

* Node
* Edge
* State
* Condition
* Execution
* Workflow Orchestration

## Platform

* Model Gateway
* Model Management
* Prompt Management
* Knowledge Management
* Agent Management
* Evaluation
* Observability
* Security
* Multi-tenancy

---

# 7. Python 的定位

不以成为 Python 专家为目标。

我的核心优势仍然是 Java 工程能力。

Python 主要用于：

* 理解 AI 生态
* 阅读 AI 项目
* 必要时编写 AI 辅助服务
* 调试模型相关代码
* 使用 Python AI SDK
* 理解 PyTorch / Transformer 等生态

不因为“AI = Python”而投入大量时间重新成为 Python 后端工程师。

---

# 8. 模块演进

当前只有 ai-core 和 ai-llm。共享领域概念归前者，聊天请求与厂商适配归后者。Embedding 接收文本，输出逐项对应的向量，没有聊天角色或会话历史。独立 ai-embedding 已暂停，待场景验证后重新评估。

文档解析、索引、工具、记忆、评估可以先用样例验证。出现独立生命周期、明确调用方或需要替换的实现后，再讨论模块化。

---

# 9. 架构设计原则

必须重点关注：

* 高内聚
* 低耦合
* 清晰模块边界
* 面向接口
* Provider / Adapter 思想
* 可扩展性
* 可替换性
* 配置与实现分离
* 核心领域与第三方 SDK 解耦
* 避免业务代码直接依赖具体模型厂商
* 避免过度抽象
* 避免为了未来需求提前设计复杂框架
* 优先简单、清晰、可演进的设计

尤其注意：

**不要为了“架构感”过度设计。**

每一次抽象都应该能够回答：

> 它解决了什么实际问题？

---

# 10. 已有 AI 项目经验

我之前已经实际参与过一个 EHR AI Platform 项目，其中已经接触过：

* LLM 接入
* Embedding
* BGE-M3
* Milvus
* OCR
* Document
* Knowledge
* KnowledgeChunk
* Document Splitter
* Retrieval
* RAG
* Query
* Prompt Builder
* Metadata
* Resolver
* Matcher
* SQL Builder

因此，ai-foundation-orbit 不应该简单复制过去的代码。

应该：

**从过去真实项目中提炼经验 → 重新抽象 → 形成通用 AI Foundation 设计。**

尤其要把过去遇到的问题转化成架构设计经验。

---

# 11. 如何选择上下文

小规模、已授权的材料可以直接提供给模型。材料超出预算或噪声影响回答时，再评估检索。问题依赖前一步结果时，考虑分步使用工具。

一种候选设计是让向量索引返回片段 ID，再从知识存储读取正文、版本与权限。优点是便于核对来源和撤销访问，代价是要处理索引滞后与回查开销。能否简化存储取决于更新频率、权限和一致性要求。

---

# 12. GitHub 项目标准

这个项目是求职 Portfolio，因此从第一天就按照优秀开源项目的标准建设。

至少逐步具备：

```text
README.md
docs/
    architecture/
    adr/
    design/
    learning/
tests/
examples/
```

重点沉淀：

* Architecture
* Design Decisions
* ADR
* Module Responsibilities
* API Design
* Example
* Test
* Engineering Practices

重要架构决策记录背景、候选方案、理由与代价。已采纳的决定见 [ADR 目录](docs/adr/)。

---

# 13. 求职导向

所有重要设计都应该考虑未来面试：

面试官可能问：

* 为什么这样拆模块？
* 为什么需要这个接口？
* 为什么不直接依赖 OpenAI SDK？
* 为什么 Vector DB 和业务数据库分开？
* 为什么 Knowledge 和 Chunk 分开？
* 为什么使用 Adapter？
* 为什么需要 Model Router？
* RAG 如何解决上下文问题？
* Agent 和 Workflow 有什么区别？
* 如何处理模型失败？
* 如何进行 Evaluation？
* 如何进行 Observability？
* 如何保证 AI 系统稳定性？
* 如何控制 Token / Cost？
* 如何设计多模型？
* 如何进行 Provider 切换？

因此，任何重要代码都必须做到：

**我能理解 + 我能解释 + 我能修改。**

---

# 14. 阶段工作方式

每阶段选一个可复现的问题，先学原理、比较方案，再一起确定架构和任务拆分。实现后检查测试、失败样例和适用边界。保留能解释下一次设计选择的结论。

当前任务和待决项见 [ROADMAP](ROADMAP.md)。GitHub 保留工程事实和设计证据，Notion 展开整体规划、设计理念、案例和反思。

---

# 15. 与 ChatGPT 协作规则

当我提出一个技术需求时，不要只给我代码。

优先说明：

1. 问题是什么
2. 为什么需要这样设计
3. 有哪些方案
4. 推荐哪个
5. 为什么
6. 模块边界是什么
7. 对未来有什么影响
8. 然后再给代码

如果我的设计存在问题，请直接指出，不要为了迎合我而默认我的方案正确。

如果我出现过度设计、过早抽象、模块职责混乱、技术栈堆砌等问题，请提醒我。

如果代码已经可以工作，也要判断：

**它是否值得作为 GitHub Portfolio 保留。**

---

# 16. 当前项目的最高原则

ai-foundation-orbit 不是为了：

“尽可能写更多代码”。

而是为了：

**通过真实工程实践，让我从 Java Developer 成长为真正理解 AI Application Architecture 的 Engineer。**

因此：

**理解 > 代码数量**

**架构质量 > 功能数量**

**工程能力 > Demo 效果**

**可解释性 > AI 自动生成**

**长期演进 > 一次性完成**

如果后续对项目进行重大修改，请优先检查是否仍然符合以上原则。
