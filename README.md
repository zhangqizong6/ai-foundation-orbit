# 🛰️ AI Foundation Orbit

> **构建属于自己的 AI 应用基础。**

**AI Foundation Orbit** 是一个基于 Java 的 AI 应用架构实践项目。

Orbit 从一个应用问题出发：**模型回答用户之前，应该看到哪些信息？**

当前已实现同步文本聊天。应用决定本轮消息和模型，Orbit 固定请求内容、选择服务并转换协议。这样的分工让我们可以分别检查应用给了什么信息、请求发往哪里、服务返回了什么。

[设计理念](ai-chat-init-context.md) · [阶段规划](ROADMAP.md) · [应用设计与评估](docs/learning/context-selection.md) · [架构决策](docs/adr/)

---

## 已实现模块

### AI Core

`ai-core` 是项目的 AI 基础领域模块，提供各 AI 能力模块共同使用的核心概念。

目前包含：

* `Model`：AI 模型基础抽象
* `Message`：AI 交互消息
* `MessageRole`：消息角色
* `MessageContent`：消息内容抽象
* `TextContent`：文本消息内容
* `Context`：AI 处理上下文
* `Metadata`：对象附加元数据

---

### AI LLM

`ai-llm` 提供大语言模型聊天能力，并基于 `ai-core` 建立统一的 LLM 调用抽象。

核心能力包括：

* `ChatModel`：聊天模型抽象
* `ChatRequest`：聊天请求
* `ChatResponse`：聊天响应
* `ChatOptions`：模型生成参数
* `ChatUsage`：Token 使用统计
* `ChatClient`：统一聊天调用入口
* `ChatModelRegistry`：聊天模型注册与管理

当前已实现 OpenAI-compatible Provider：

```text
ChatClient
    ↓
ChatModelRegistry
    ↓
ChatModel
    ↓
OpenAiChatModel
    ↓
OpenAiClient
    ↓
OpenAI-compatible API
```

支持通过 Spring Boot 配置注册多个聊天模型，并通过统一的 `ChatClient` 进行调用。

启用 Spring Boot 自动配置的应用引入 `ai-llm` 并配置模型后，可直接注入 `ChatClient`，无需扫描 Orbit 的包。应用自行声明 `ChatClient` 时，默认实现会让位。若排除 OpenAI 自动配置，可提供自己的 `ChatModelRegistry` 以继续使用默认客户端。

### 多服务配置

下面让本机和远端服务都运行同名模型。用 `new ChatRequest("local", context)` 或 `new ChatRequest("cloud", context)` 选择服务，响应的 `getModelId()` 保留调用时的名字。

```yaml
ai:
  llm:
    openai:
      base-url: https://example.invalid/v1
      api-key: ${AI_LLM_API_KEY}
      models:
        - model-id: cloud
          remote-model: qwen3
        - model-id: local
          remote-model: qwen3
          endpoint:
            base-url: http://localhost:11434/v1
```

将示例地址和模型名换成实际部署值。每个 `model-id` 必须唯一。省略 `remote-model` 时沿用 `model-id`。省略 `endpoint` 时使用全局客户端。独立端点必须指定 `base-url`，需要认证时配置 `endpoint.api-key`，未配置时内置客户端不发送认证头，也不继承全局密钥。

---

## 为什么区分会话与请求

用户发出问题后，会话还可以继续变化。构造 `ChatRequest` 时会复制消息序列和元数据映射，后续追加的消息不会进入这一轮。消息内容、元数据中的值和生成选项仍可能共享引用。详见[请求快照](docs/adr/0002-chat-request-snapshot.md)。

调用方通过[异常码](docs/adr/0001-chat-errors.md)区分输入、配置、服务和响应问题，通过[逻辑模型 ID](docs/adr/0003-openai-model-routing.md)区分同名模型的不同部署。

---

## 本地构建与测试

使用 JDK 8 和支持 Java 8 的 Maven 3.9.x，在仓库根目录执行：

```bash
mvn --batch-mode --no-transfer-progress verify
```

默认验证无需模型凭据。GitHub Actions 对推送到 `main` 的提交以及以 `main` 为目标的 PR 执行相同命令。

OpenAI 兼容服务集成测试需要显式启用。配置环境变量 `AI_LLM_API_KEY` 后，可使用仓库的 `show` 配置运行：

```bash
mvn --batch-mode --no-transfer-progress -Dorbit.live-tests=true -Dspring.profiles.active=show test
```

仓库协作约定见 [AGENTS.md](AGENTS.md)。

---

> 🛰️ **Build the foundation. Explore the orbit.**
