# P1 · 从一条聊天请求理解 Orbit V1

审查基线 [17c4dd2](https://github.com/zhangqizong6/ai-foundation-orbit/commit/17c4dd21cb940c0764d911aa94d2e0f6a46fa3b1) · 2026-12-24

第一个产品验收场景是让一个包名为 `example.consumer` 的 Spring Boot 应用引入 `ai-llm`，仅配置模型后注入 `ChatClient`，发出一轮文本对话，拿到回复与用量。下面区分当前行为和待验证的设计建议。

## 1. 从入口读到返回值

[父 POM](../pom.xml) 聚合两个模块，管理 Spring Boot 2.7.18 BOM、Java 8 编译参数和 Surefire 3.1.2。项目版本为 1.0。

| 归属 | 当前责任 | 边界 |
| --- | --- | --- |
| [ai-core](../ai-core/pom.xml) | Model、Message、MessageRole、MessageContent、TextContent、Context、Metadata | 仅有测试依赖，无 Spring 和厂商依赖 |
| [ai-llm](../ai-llm/pom.xml) | 请求、响应、选项、用量、路由与 ChatModel | 依赖 core，当前也引入 Web starter，接入方需注意传递依赖 |
| [OpenAI 适配器](../ai-llm/src/main/java/com/foundation/ai/llm/provider/openai) | 配置绑定、模型实例、协议 DTO、认证和 HTTP | 目前是 llm 内的包。第二个厂商或独立发布需求出现后再评估拆包 |

1. 调用方把 SYSTEM 和 USER 消息依次放进 Context，用模型 ID、上下文、选项和元数据构造 ChatRequest。
2. DefaultChatClient 按 ID 查 DefaultChatModelRegistry。找不到时抛 IllegalArgumentException，重复注册同一 ID 也会失败。ChatClient 负责选模型，ChatModel 负责执行。二者签名相同，写测试时可以分别替换。
3. [OpenAiChatModel](../ai-llm/src/main/java/com/foundation/ai/llm/provider/openai/OpenAiChatModel.java) 使用实例的模型 ID，把角色和文本按原顺序转换为消息。temperature 和 max_tokens 来自选项。上下文和请求的 Metadata 没有自动发往厂商。
4. OpenAiClient 拼接 chat/completions，携带 Bearer 认证，调用 RestTemplate。一个配置中的多个模型共用同一端点和凭据。
5. 适配器取首个 choice，构造 ASSISTANT 消息，返回注册 ID，响应 id 进入 responseId。缺失 usage 时三个计数均为 null，统计层应保留“未知”含义。调用方自行决定是否把回复追加回 Context。

**动手推演**　构造请求后调用 `context.clearMessages()`，再调用 chat 会发出什么？ChatRequest 保存 Context 引用，getMessages 返回只读视图，转换时看到的是空列表。final 只固定引用。Metadata 构造时浅复制 Map，asMap 仍是实时视图，Message 也保留传入的 Metadata。当前宜为每次调用单独准备上下文。若后续引入异步队列，再讨论快照时机和复制成本。

## 2. 按影响排序的审查结果

以下是源码推断和建议验证的行为，尚未运行这些新增场景。

| 优先顺序 | 证据及影响 | 建议与验收 |
| --- | --- | --- |
| 1 · 外部应用接入 | spring.factories 加载 OpenAiAutoConfiguration，仅声明 RestTemplate、OpenAiClient 和注册表。DefaultChatClient 依赖组件扫描。测试启动类在 com.foundation.ai.llm 下，可能掩盖外部应用缺少入口 Bean 的问题 | 用独立包的 @EnableAutoConfiguration 测试上下文，不扫描 Orbit。先复现，再考虑按 ChatClient 类型条件装配默认实现。默认、原有扫描、自定义实现三种场景均应只有一个入口，保留用户实现 |
| 2 · 文本边界 | MessageContent 允许扩展，适配器直接强转 TextContent。TOOL 枚举可用，但 DTO 仅有 role、content。空上下文可到达 HTTP | 在适配器发请求前识别不支持的内容与角色，明确空列表策略。用自定义 MessageContent、TOOL、空列表分别断言错误与零次 HTTP 调用。保留 core 扩展点 |
| 3 · 异常响应 | 已检查 null 响应、空 choices、缺失 message。首项为 null 会空指针，content 为 null 会由 TextContent 抛参数异常，易误判为调用方错误 | 在映射层区分非文本结果和无效响应。覆盖 choices=[null]、缺失 message、空值 content、正常文本但无 usage。错误带阶段和模型 ID，避免原始响应泄露 |
| 4 · 配置和传输 | baseUrl 未设置时会在 endsWith 处失败。默认 RestTemplate 未显式设超时，宿主的同类型 Bean 可能改变适配器行为 | 启用模型时检查端点，未配置模型时保留空注册表。验证 URL 末尾斜杠、宿主自带客户端、401、429、5xx 和超时。记录耗时、状态与请求标识，避免记录密钥、完整提示词和响应正文 |
| 5 · 路由与协议 | 注册表使用 HashMap 和先检查再写入，运行时并发注册缺少保障。角色名使用系统区域转换小写 | 当前限定启动期注册的使用方式。验证重复、空白和未知 ID。用土耳其语区域验证 ASSISTANT，建议协议转换使用 Locale.ROOT |

## 3. 默认测试能证明什么

[基线 CI](https://github.com/zhangqizong6/ai-foundation-orbit/actions/runs/45428883607) 成功。[MessageTest](../ai-core/src/test/java/MessageTest.java) 有三个用例，覆盖正常构造、空角色和空内容对象。[OpenAiChatModelTest](../ai-llm/src/test/java/com/foundation/ai/llm/OpenAiChatModelTest.java) 需要显式开启。默认构建无法证明外部应用装配、路由或 HTTP 映射正确。

P2 的第一批测试按以下顺序实现，均无需真实模型凭据。

1. **启动**　使用 ApplicationContextRunner 和外部包配置，走自动配置发现机制。断言入口 Bean 数量及用户 Bean 身份。
2. **路由**　用两个返回不同标记的假 ChatModel，验证仅目标模型收到原请求。未知 ID 不应执行任何模型。
3. **协议**　用 MockRestServiceServer 绑定测试 RestTemplate，使用虚构凭据。断言 POST 地址、认证、消息顺序、参数 JSON 名称和缺省选项的序列化行为。模拟文本、缺失用量和异常响应，检查回复、responseId 与错误归类。
4. **回归**　按 [README](../README.md) 在 JDK 8 执行 `mvn --batch-mode --no-transfer-progress verify`，检查 Surefire 中确实执行了 llm 离线用例。真实服务测试保持可选。

## 4. 学习路线和交付边界

| 阶段 | 学习问题 | 可验收成果 |
| --- | --- | --- |
| P2 · 同步聊天 | Spring 如何发现入口？协议错误在哪一层处理？ | 外部应用能注入并完成一次模拟对话，失败路径有断言。先完成上述验证，再单独设计流式取消和结构化输出 |
| P3 · 语义检索 | 换模型后向量维度和距离度量如何变化？ | embedding 负责文本到向量，vector 负责索引与查询，固定语料比较 Top-K |
| P4 · 文档与知识库 | 如何使重建索引后仍能定位原文？ | document 解析和切分，knowledge 协调版本、嵌入与写入，验证更新和删除 |
| P5 · RAG | 答错源于没检索到还是没用好证据？ | 用固定问答集分别评估召回、引用和无证据拒答 |
| P6–P8 · 工具、工作流、平台 | 哪些操作需要授权，失败后如何恢复？ | 从只读工具开始，再做可恢复流程、追踪和成本评估 |

后续能力是候选职责。等真实调用出现再建模块，保持 ai-core 独立。P2 暂不引入额外 SDK、运行时热注册或新异常体系。公开接口、依赖方向或兼容性变更在确定后写入 docs/adr/。建议测试与修复分开提交，便于复核失败原因和行为变化。
