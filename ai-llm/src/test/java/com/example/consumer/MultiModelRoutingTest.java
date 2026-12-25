package com.example.consumer;

import com.foundation.ai.core.context.Context;
import com.foundation.ai.core.message.Message;
import com.foundation.ai.core.message.MessageRole;
import com.foundation.ai.core.message.TextContent;
import com.foundation.ai.llm.chat.ChatRequest;
import com.foundation.ai.llm.client.ChatClient;
import com.foundation.ai.llm.exception.ChatException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class MultiModelRoutingTest {

    private static final String ANSWER = "{\"choices\":[{\"message\":{\"content\":\"ok\"}}]}";
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(ChatClientAutoConfigurationTest.ConsumerApplication.class)
            .withPropertyValues("ai.llm.openai.base-url=https://default.invalid/v1",
                    "ai.llm.openai.api-key=default-test",
                    "ai.llm.openai.models[0].model-id=legacy");

    @Test
    void routesSameRemoteNameToDistinctServicesAndPreservesLogicalIds() {
        runner.withPropertyValues(
                "ai.llm.openai.models[1].model-id=backup",
                "ai.llm.openai.models[1].remote-model=legacy",
                "ai.llm.openai.models[1].endpoint.base-url=https://backup.invalid/v1/",
                "ai.llm.openai.models[1].endpoint.api-key=backup-test")
                .run(context -> {
                    ChatClient client = context.getBean(ChatClient.class);
                    MockRestServiceServer server = MockRestServiceServer.bindTo(context.getBean(RestTemplate.class)).build();
                    server.expect(requestTo("https://backup.invalid/v1/chat/completions"))
                            .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer backup-test"))
                            .andExpect(jsonPath("$.model").value("legacy"))
                            .andRespond(withSuccess(ANSWER, MediaType.APPLICATION_JSON));
                    server.expect(requestTo("https://default.invalid/v1/chat/completions"))
                            .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer default-test"))
                            .andExpect(jsonPath("$.model").value("legacy"))
                            .andRespond(withSuccess(ANSWER, MediaType.APPLICATION_JSON));

                    assertThat(client.chat(request("backup")).getModelId()).isEqualTo("backup");
                    assertThat(client.chat(request("legacy")).getModelId()).isEqualTo("legacy");
                    server.verify();
                });
    }

    @Test
    void localEndpointNeverInheritsDefaultBearerToken() {
        runner.withPropertyValues(
                "ai.llm.openai.models[1].model-id=local",
                "ai.llm.openai.models[1].endpoint.base-url=http://local.invalid/v1")
                .run(context -> {
                    MockRestServiceServer server = MockRestServiceServer.bindTo(context.getBean(RestTemplate.class)).build();
                    server.expect(requestTo("http://local.invalid/v1/chat/completions"))
                            .andExpect(req -> assertThat(req.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)).isFalse())
                            .andExpect(jsonPath("$.model").value("local"))
                            .andRespond(withSuccess(ANSWER, MediaType.APPLICATION_JSON));

                    context.getBean(ChatClient.class).chat(request("local"));
                    server.verify();
                });
    }

    @Test
    void rejectsEndpointKeyWithoutAddress() {
        runner.withPropertyValues("ai.llm.openai.models[0].endpoint.api-key=isolated-test")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).hasRootCauseInstanceOf(ChatException.class)
                            .hasStackTraceContaining("endpoint.base-url");
                });
    }

    @Test
    void duplicateLogicalIdsFailAtStartup() {
        runner.withPropertyValues("ai.llm.openai.models[1].model-id=legacy",
                "ai.llm.openai.models[1].remote-model=another")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).hasRootCauseInstanceOf(IllegalArgumentException.class)
                            .hasStackTraceContaining("already registered: legacy");
                });
    }

    private ChatRequest request(String modelId) {
        Context context = new Context();
        context.addMessage(new Message(MessageRole.USER, new TextContent("hello")));
        return new ChatRequest(modelId, context);
    }
}
