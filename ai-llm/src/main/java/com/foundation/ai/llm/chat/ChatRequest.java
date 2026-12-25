package com.foundation.ai.llm.chat;

import com.foundation.ai.llm.exception.ChatException;
import com.foundation.ai.llm.exception.ChatException.Code;
import com.foundation.ai.core.context.Context;
import com.foundation.ai.core.message.Message;
import com.foundation.ai.core.metadata.Metadata;

/**
 * 构造时保存会话历史及各层元数据的结构快照。每轮对话应创建新请求。
 * 消息内容、自定义元数据值和选项按引用共享，应使用不可变对象。
 *
 * @ClassName: ChatRequest
 * @description: 大语言模型聊天请求，封装模型标识、聊天上下文、模型参数及请求元数据
 * @author: zhangqz
 * @date: 2026/9/6
 */
public final class ChatRequest {

    private final String modelId;

    private final Context context;

    private final ChatOptions options;

    private final Metadata metadata;

    public ChatRequest(String modelId, Context context) {
        this(modelId, context, new ChatOptions(), new Metadata());
    }

    public ChatRequest(String modelId, Context context, ChatOptions options, Metadata metadata) {

        if (modelId == null || modelId.trim().isEmpty()) {
            throw new ChatException(Code.INVALID_REQUEST, "Chat modelId must not be empty");
        }

        if (context == null) {
            throw new ChatException(Code.INVALID_REQUEST, "Chat context must not be null");
        }

        if (options == null) {
            throw new ChatException(Code.INVALID_REQUEST, "Chat options must not be null");
        }

        if (metadata == null) {
            throw new ChatException(Code.INVALID_REQUEST, "Chat metadata must not be null");
        }

        this.modelId = modelId;
        this.context = copyContext(context);
        this.options = options;
        this.metadata = new Metadata(metadata.asMap());
    }

    private static Context copyContext(Context source) {
        Context copy = new Context();
        source.getMetadata().asMap().forEach(copy.getMetadata()::put);
        for (Message message : source.getMessages()) {
            Metadata messageMetadata = new Metadata(message.getMetadata().asMap());
            copy.addMessage(new Message(message.getRole(), message.getContent(), messageMetadata));
        }
        return copy;
    }

    public String getModelId() {
        return modelId;
    }

    /** 返回独立副本，修改它不会更新本次请求。 */
    public Context getContext() {
        return copyContext(context);
    }

    public ChatOptions getOptions() {
        return options;
    }

    /** 返回请求元数据的浅拷贝。 */
    public Metadata getMetadata() {
        return new Metadata(metadata.asMap());
    }
}

