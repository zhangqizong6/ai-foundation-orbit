package com.foundation.ai.llm.autoconfigure;

import com.foundation.ai.llm.client.ChatClient;
import com.foundation.ai.llm.client.DefaultChatClient;
import com.foundation.ai.llm.provider.openai.OpenAiAutoConfiguration;
import com.foundation.ai.llm.registry.ChatModelRegistry;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * 提供统一聊天入口，复用应用或 Provider 注册的模型中心。
 */
@AutoConfiguration(after = OpenAiAutoConfiguration.class)
public class ChatClientAutoConfiguration {

    @Bean
    @ConditionalOnBean(ChatModelRegistry.class)
    @ConditionalOnMissingBean(ChatClient.class)
    public DefaultChatClient defaultChatClient(ChatModelRegistry registry) {
        return new DefaultChatClient(registry);
    }
}
