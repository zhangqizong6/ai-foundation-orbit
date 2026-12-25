package com.foundation.ai.llm.provider.openai;

import com.foundation.ai.llm.exception.ChatException;
import com.foundation.ai.llm.exception.ChatException.Code;
import com.foundation.ai.core.message.Message;
import com.foundation.ai.core.message.MessageRole;
import com.foundation.ai.core.message.TextContent;
import com.foundation.ai.core.metadata.Metadata;
import com.foundation.ai.llm.chat.ChatRequest;
import com.foundation.ai.llm.chat.ChatResponse;
import com.foundation.ai.llm.chat.ChatUsage;
import com.foundation.ai.llm.provider.openai.dto.OpenAiChatRequest;
import com.foundation.ai.llm.provider.openai.dto.OpenAiChatResponse;
import com.foundation.ai.llm.provider.openai.dto.OpenAiChoice;
import com.foundation.ai.llm.provider.openai.dto.OpenAiMessage;
import com.foundation.ai.llm.provider.openai.dto.OpenAiUsage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 仅负责 Orbit 文本消息与 OpenAI 兼容 DTO 之间的转换。 */
final class OpenAiChatMapper {

    private OpenAiChatMapper() {
    }

    static OpenAiChatRequest toRequest(String modelId, ChatRequest request) {
        if (request == null) {
            throw new ChatException(Code.INVALID_REQUEST, "Chat request must not be null");
        }

        List<OpenAiMessage> messages = new ArrayList<>();
        for (Message message : request.getContext().getMessages()) {
            if (!(message.getContent() instanceof TextContent)) {
                throw new ChatException(Code.INVALID_REQUEST, "OpenAI requires text messages");
            }
            String role = message.getRole().name().toLowerCase(Locale.ROOT);
            String text = ((TextContent) message.getContent()).getText();
            messages.add(new OpenAiMessage(role, text));
        }

        OpenAiChatRequest payload = new OpenAiChatRequest();
        payload.setModel(modelId);
        payload.setMessages(messages);
        payload.setTemperature(request.getOptions().getTemperature());
        payload.setMaxTokens(request.getOptions().getMaxTokens());
        return payload;
    }

    static ChatResponse toResponse(String modelId, OpenAiChatResponse response) {
        if (response == null) {
            throw new ChatException(Code.INVALID_RESPONSE, "OpenAI response must not be null");
        }

        if (response.getChoices() == null || response.getChoices().isEmpty()) {
            throw new ChatException(Code.INVALID_RESPONSE, "OpenAI response does not contain choices");
        }

        OpenAiChoice choice = response.getChoices().get(0);

        if (choice == null || choice.getMessage() == null) {
            throw new ChatException(Code.INVALID_RESPONSE, "OpenAI response message must not be null");
        }

        OpenAiMessage responseMessage = choice.getMessage();

        // 兼容省略角色的服务，避免将明确标为其他角色的消息当作模型回答。
        if (responseMessage.getRole() != null && !"assistant".equalsIgnoreCase(responseMessage.getRole())) {
            throw new ChatException(Code.INVALID_RESPONSE, "Unexpected OpenAI response role");
        }
        if (responseMessage.getContent() == null) {
            throw new ChatException(Code.INVALID_RESPONSE, "OpenAI response content must not be null");
        }

        Message message = new Message(MessageRole.ASSISTANT, new TextContent(responseMessage.getContent()));

        OpenAiUsage usage = response.getUsage();

        ChatUsage chatUsage = new ChatUsage(
                usage == null ? null : usage.getPromptTokens(),
                usage == null ? null : usage.getCompletionTokens(),
                usage == null ? null : usage.getTotalTokens()
        );

        Metadata metadata = new Metadata();

        if (response.getId() != null) {
            metadata.put("responseId", response.getId());
        }

        if (choice.getFinishReason() != null) {
            metadata.put("finishReason", choice.getFinishReason());
        }

        return new ChatResponse(message, modelId, chatUsage, metadata);
    }
}
