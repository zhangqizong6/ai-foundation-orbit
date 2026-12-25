package com.foundation.ai.llm.provider.openai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @ClassName: OpenAiChoice
 * @description: OpenAI兼容聊天接口响应选项
 * @author: zhangqz
 * @date: 2026/9/6
 */
public class OpenAiChoice {

    private Integer index;

    private OpenAiMessage message;

    @JsonProperty("finish_reason")
    private String finishReason;

    public String getFinishReason() {
        return finishReason;
    }

    public void setFinishReason(String finishReason) {
        this.finishReason = finishReason;
    }

    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public OpenAiMessage getMessage() {
        return message;
    }

    public void setMessage(OpenAiMessage message) {
        this.message = message;
    }
}
