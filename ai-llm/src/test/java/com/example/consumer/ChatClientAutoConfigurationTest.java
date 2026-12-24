package com.example.consumer;

import com.foundation.ai.llm.client.ChatClient;
import com.foundation.ai.llm.client.DefaultChatClient;
import com.foundation.ai.llm.provider.openai.OpenAiAutoConfiguration;
import com.foundation.ai.llm.registry.ChatModelRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ChatClientAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(ConsumerApplication.class)
            .withPropertyValues("ai.llm.openai.models[0].model-id=offline");

    @Test
    void discoversDefaultClientWithoutScanningOrbit() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(ChatClient.class);
            assertThat(context.getBean(ChatClient.class)).isInstanceOf(DefaultChatClient.class);
            assertThat(context.getBean(ChatModelRegistry.class).get("offline")).isNotNull();
        });
    }

    @Test
    void backsOffForApplicationClient() {
        ChatClient custom = mock(ChatClient.class);
        runner.withBean(ChatClient.class, () -> custom).run(context -> {
            assertThat(context).hasSingleBean(ChatClient.class).doesNotHaveBean(DefaultChatClient.class);
            assertThat(context.getBean(ChatClient.class)).isSameAs(custom);
        });
    }

    @Test
    void acceptsApplicationRegistryWithoutOpenAi() {
        runner.withPropertyValues("spring.autoconfigure.exclude=" + OpenAiAutoConfiguration.class.getName())
                .withBean(ChatModelRegistry.class, () -> mock(ChatModelRegistry.class))
                .run(context -> assertThat(context).hasSingleBean(ChatClient.class));
    }

    @Test
    void skipsDefaultClientWithoutRegistry() {
        runner.withPropertyValues("spring.autoconfigure.exclude=" + OpenAiAutoConfiguration.class.getName())
                .run(context -> assertThat(context).doesNotHaveBean(ChatClient.class));
    }

    // 通过 Boot 发现自动配置，不扫描 Orbit，也不直接导入被测配置。
    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class ConsumerApplication {
    }
}
