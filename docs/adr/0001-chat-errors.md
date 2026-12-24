# P2-03 聊天调用异常

默认客户端曾把参数错误和未知模型都报告为 IllegalArgumentException，调用方还需要认识 Spring HTTP 异常。为避免按消息字符串判断，ai-llm 采用一个非受检 ChatException 和枚举 Code。当前几种失败共享相同信息，暂不为每类错误增加子类。ai-core 和模块依赖保持不变。

| getCode() | 触发条件 | 处理建议 |
| --- | --- | --- |
| INVALID_REQUEST | ChatRequest 参数无效、请求为空或不支持的内容 | 修正输入 |
| MODEL_NOT_FOUND | 模型 ID 未注册 | 检查模型选择 |
| INVALID_CONFIGURATION | OpenAI baseUrl 缺失或格式不支持 | 检查 HTTP(S) 基础地址，去掉查询串与片段 |
| PROVIDER_FAILURE | HTTP 错误或网络异常 | 检查 getHttpStatus()，超时等情况为 null |
| INVALID_RESPONSE | 无法解析响应或缺少首个回答的文本 | 检查服务协议 |

迁移时将 ChatRequest 和默认聊天链路上的原有异常捕获改为捕获 ChatException，并按 getCode() 分支。HTTP 层保留原始 cause，可能含响应正文或 URL，不要直接展示给用户。注册表重复注册、组件构造校验仍用 IllegalArgumentException。自定义模型应主动遵守此契约，客户端不兜底包装未知程序错误。
