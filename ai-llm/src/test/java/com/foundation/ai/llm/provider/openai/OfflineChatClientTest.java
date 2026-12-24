package com.foundation.ai.llm.provider.openai;

import com.foundation.ai.core.context.Context;
import com.foundation.ai.core.message.Message;
import com.foundation.ai.core.message.MessageRole;
import com.foundation.ai.core.message.TextContent;
import com.foundation.ai.core.metadata.Metadata;
import com.foundation.ai.llm.chat.ChatOptions;
import com.foundation.ai.llm.chat.ChatRequest;
import com.foundation.ai.llm.chat.ChatResponse;
import com.foundation.ai.llm.client.ChatClient;
import com.foundation.ai.llm.client.DefaultChatClient;
import com.foundation.ai.llm.registry.DefaultChatModelRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OfflineChatClientTest {

    private static final String BASE_URL = "https://orbit.invalid/v1";
    private static final String ENDPOINT = BASE_URL + "/chat/completions";
    private static final String ANSWER =
            "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"hello\"}}]}";

    private final RestTemplate http = new RestTemplate();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(http).build();
    private final OpenAiProperties properties = new OpenAiProperties();
    private final OpenAiClient provider = new OpenAiClient(http, properties);
    private final OpenAiChatModel first = new OpenAiChatModel("first", provider);
    private final DefaultChatModelRegistry registry = new DefaultChatModelRegistry(
            Arrays.asList(first, new OpenAiChatModel("second", provider)));
    private final ChatClient client = new DefaultChatClient(registry);

    OfflineChatClientTest() {
        properties.setBaseUrl(BASE_URL);
        properties.setApiKey("offline-test");
    }

    @ParameterizedTest
    @ValueSource(strings = {BASE_URL, BASE_URL + "/"})
    void routesToSelectedModelAndMapsConversation(String baseUrl) {
        properties.setBaseUrl(baseUrl);
        Context context = new Context();
        context.addMessage(new Message(MessageRole.SYSTEM, new TextContent("translate")));
        context.addMessage(new Message(MessageRole.USER, new TextContent("你好")));
        ChatRequest request = new ChatRequest("second", context, new ChatOptions(0.2, 64), new Metadata());

        server.expect(requestTo(ENDPOINT))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer offline-test"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"model\":\"second\",\"messages\":["
                        + "{\"role\":\"system\",\"content\":\"translate\"},"
                        + "{\"role\":\"user\",\"content\":\"你好\"}],"
                        + "\"temperature\":0.2,\"max_tokens\":64}", true))
                .andRespond(withSuccess("{\"id\":\"r1\",\"choices\":["
                        + "{\"message\":{\"role\":\"assistant\",\"content\":\"hello\"}},"
                        + "{\"message\":{\"role\":\"assistant\",\"content\":\"hi\"}}],"
                        + "\"usage\":{\"prompt_tokens\":5,\"completion_tokens\":2,\"total_tokens\":7}}",
                        MediaType.APPLICATION_JSON));

        ChatResponse response = client.chat(request);

        server.verify();
        assertThat(response.getModelId()).isEqualTo("second");
        assertThat(response.getMessage().getRole()).isEqualTo(MessageRole.ASSISTANT);
        assertThat(((TextContent) response.getMessage().getContent()).getText()).isEqualTo("hello");
        assertThat(response.getMetadata().get("responseId")).isEqualTo("r1");
        assertThat(response.getUsage().getPromptTokens()).isEqualTo(5);
        assertThat(response.getUsage().getCompletionTokens()).isEqualTo(2);
        assertThat(response.getUsage().getTotalTokens()).isEqualTo(7);
    }

    @Test
    void missingUsageRemainsUnknown() {
        server.expect(requestTo(ENDPOINT)).andExpect(jsonPath("$.model").value("first"))
                .andRespond(withSuccess(ANSWER, MediaType.APPLICATION_JSON));

        ChatResponse response = client.chat(requestFor("first"));

        server.verify();
        assertThat(response.getUsage().getPromptTokens()).isNull();
        assertThat(response.getUsage().getCompletionTokens()).isNull();
        assertThat(response.getUsage().getTotalTokens()).isNull();
        assertThat(response.getMetadata().contains("responseId")).isFalse();
    }

    @Test
    void duplicateRegistrationPreservesOriginalModel() {
        assertThatThrownBy(() -> registry.register(new OpenAiChatModel("first", provider)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("first");
        assertThat(registry.get("first")).isSameAs(first);
    }

    @Test
    void unknownModelFailsBeforeHttp() {
        assertThatThrownBy(() -> client.chat(requestFor("unknown")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("unknown");
        server.verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"choices\":[]}", "{\"choices\":[{}]}"})
    void rejectsIncompleteResponses(String body) {
        server.expect(requestTo(ENDPOINT)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.chat(requestFor("first")))
                .isInstanceOf(IllegalStateException.class);
        server.verify();
    }

    @Test
    void surfacesHttpFailure() {
        server.expect(requestTo(ENDPOINT)).andRespond(withServerError());

        assertThatThrownBy(() -> client.chat(requestFor("first")))
                .isInstanceOf(HttpServerErrorException.class);
        server.verify();
    }

    private ChatRequest requestFor(String modelId) {
        Context context = new Context();
        context.addMessage(new Message(MessageRole.USER, new TextContent("hello")));
        return new ChatRequest(modelId, context);
    }
}
