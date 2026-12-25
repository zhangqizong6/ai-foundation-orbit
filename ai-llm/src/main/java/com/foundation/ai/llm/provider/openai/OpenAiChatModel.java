package com.foundation.ai.llm.provider.openai;

import com.foundation.ai.core.metadata.Metadata;
import com.foundation.ai.llm.chat.ChatModel;
import com.foundation.ai.llm.chat.ChatRequest;
import com.foundation.ai.llm.chat.ChatResponse;
import com.foundation.ai.llm.provider.openai.dto.OpenAiChatRequest;
import com.foundation.ai.llm.provider.openai.dto.OpenAiChatResponse;

/**
 * @ClassName: OpenAiChatModel
 * @description: OpenAI兼容聊天模型实现，将AI领域聊天请求转换为OpenAI兼容接口调用
 * @author: zhangqz
 * @date: 2026/9/6
 */
public class OpenAiChatModel implements ChatModel {

    private final String modelId;

    private final String remoteModel;

    private final OpenAiClient client;

    public OpenAiChatModel(String modelId, OpenAiClient client) {
        this(modelId, modelId, client);
    }

    OpenAiChatModel(String modelId, String remoteModel, OpenAiClient client) {

        if (modelId == null || modelId.trim().isEmpty()) {
            throw new IllegalArgumentException("OpenAI modelId must not be empty");
        }

        if (client == null) {
            throw new IllegalArgumentException("OpenAiClient must not be null");
        }

        this.modelId = modelId;
        this.remoteModel = remoteModel;
        this.client = client;
    }

    @Override
    public ChatResponse chat(ChatRequest request) {

        OpenAiChatRequest payload = OpenAiChatMapper.toRequest(remoteModel, request);
        OpenAiChatResponse response = client.chat(payload);
        return OpenAiChatMapper.toResponse(modelId, response);
    }

    @Override
    public String getModelId() {
        return modelId;
    }

    @Override
    public String getProvider() {
        return "openai";
    }

    @Override
    public Metadata getMetadata() {
        return new Metadata();
    }
}
