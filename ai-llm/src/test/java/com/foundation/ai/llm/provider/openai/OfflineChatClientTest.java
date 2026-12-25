package com.foundation.ai.llm.provider.openai;

import com.foundation.ai.core.context.Context;
import com.foundation.ai.core.message.Message;
import com.foundation.ai.core.message.MessageContent;
import com.foundation.ai.core.message.MessageRole;
import com.foundation.ai.core.message.TextContent;
import com.foundation.ai.core.metadata.Metadata;
import com.foundation.ai.llm.chat.ChatOptions;
import com.foundation.ai.llm.chat.ChatRequest;
import com.foundation.ai.llm.chat.ChatResponse;
import com.foundation.ai.llm.client.ChatClient;
import com.foundation.ai.llm.client.DefaultChatClient;
import com.foundation.ai.llm.registry.DefaultChatModelRegistry;
import com.foundation.ai.llm.exception.ChatException;
import com.foundation.ai.llm.exception.ChatException.Code;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import java.net.SocketTimeoutException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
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
    @ResourceLock("java.util.Locale.default")
    void preservesHistoryAndOmitsUnsetOptionsInTurkishLocale() {
        Context context = new Context();
        context.addMessage(new Message(MessageRole.USER, new TextContent("first question")));
        context.addMessage(new Message(MessageRole.ASSISTANT, new TextContent("first answer")));
        context.addMessage(new Message(MessageRole.USER, new TextContent("next")));
        server.expect(requestTo(ENDPOINT))
                .andExpect(content().json("{\"model\":\"first\",\"messages\":["
                        + "{\"role\":\"user\",\"content\":\"first question\"},"
                        + "{\"role\":\"assistant\",\"content\":\"first answer\"},"
                        + "{\"role\":\"user\",\"content\":\"next\"}]}", true))
                .andRespond(withSuccess(ANSWER, MediaType.APPLICATION_JSON));

        Locale previous = Locale.getDefault();
        Locale display = Locale.getDefault(Locale.Category.DISPLAY);
        Locale format = Locale.getDefault(Locale.Category.FORMAT);
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            client.chat(new ChatRequest("first", context));
        } finally {
            Locale.setDefault(previous);
            Locale.setDefault(Locale.Category.DISPLAY, display);
            Locale.setDefault(Locale.Category.FORMAT, format);
        }
        server.verify();
    }

    @Test
    void preservesFirstFinishReasonAndPartialUsage() {
        String body = "{\"choices\":[{\"message\":{\"content\":\"partial\"},\"finish_reason\":\"length\"},"
                + "{\"message\":{\"content\":\"other\"},\"finish_reason\":\"stop\"}],"
                + "\"usage\":{\"completion_tokens\":0}}";
        server.expect(requestTo(ENDPOINT)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        ChatResponse response = client.chat(requestFor("first"));

        server.verify();
        assertThat(response.getMetadata().get("finishReason")).isEqualTo("length");
        assertThat(response.getMessage().getRole()).isEqualTo(MessageRole.ASSISTANT);
        assertThat(((TextContent) response.getMessage().getContent()).getText()).isEqualTo("partial");
        assertThat(response.getUsage().getCompletionTokens()).isZero();
        assertThat(response.getUsage().getPromptTokens()).isNull();
        assertThat(response.getUsage().getTotalTokens()).isNull();
    }

    @Test
    void rejectsUserMessageReturnedAsAnswer() {
        String body = "{\"choices\":[{\"message\":{\"role\":\"user\",\"content\":\"echo\"}}]}";
        server.expect(requestTo(ENDPOINT)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
        assertThat(failure(requestFor("first")).getCode()).isEqualTo(Code.INVALID_RESPONSE);
        server.verify();
    }

    @Test
    void sendsOnlyHistoryPresentWhenRequestWasCreated() {
        Context session = new Context();
        session.addMessage(new Message(MessageRole.USER, new TextContent("original")));
        ChatRequest request = new ChatRequest("first", session);
        session.clearMessages();
        session.addMessage(new Message(MessageRole.USER, new TextContent("later")));

        server.expect(requestTo(ENDPOINT))
                .andExpect(content().json("{\"model\":\"first\",\"messages\":["
                        + "{\"role\":\"user\",\"content\":\"original\"}]}", true))
                .andRespond(withSuccess(ANSWER, MediaType.APPLICATION_JSON));

        client.chat(request);
        server.verify();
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
        assertThat(response.getMetadata().contains("finishReason")).isFalse();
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
        ChatException error = failure(requestFor("unknown"));
        assertThat(error.getCode()).isEqualTo(Code.MODEL_NOT_FOUND);
        assertThat(error).hasMessageContaining("unknown");
        server.verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{}", "{\"choices\":[]}", "{\"choices\":[{}]}",
            "{\"choices\":[null]}", "{\"choices\":[{\"message\":{\"content\":null}}]}"})
    void rejectsIncompleteResponses(String body) {
        server.expect(requestTo(ENDPOINT)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        assertThat(failure(requestFor("first")).getCode()).isEqualTo(Code.INVALID_RESPONSE);
        server.verify();
    }

    @Test
    void surfacesHttpFailure() {
        server.expect(requestTo(ENDPOINT)).andRespond(withServerError());

        ChatException error = failure(requestFor("first"));
        assertThat(error.getCode()).isEqualTo(Code.PROVIDER_FAILURE);
        assertThat(error.getHttpStatus()).isEqualTo(500);
        assertThat(error).hasCauseInstanceOf(HttpServerErrorException.class);
        server.verify();
    }

    @Test
    void rejectsInvalidInputBeforeHttp() {
        assertThat(failure(null).getCode()).isEqualTo(Code.INVALID_REQUEST);
        ChatException error = catchThrowableOfType(() -> requestFor(" "), ChatException.class);
        assertThat(error.getCode()).isEqualTo(Code.INVALID_REQUEST);

        Context context = new Context();
        context.addMessage(new Message(MessageRole.USER, new MessageContent() {}));
        assertThat(failure(new ChatRequest("first", context)).getCode()).isEqualTo(Code.INVALID_REQUEST);
        server.verify();
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.NullSource
    @ValueSource(strings = {" ", "bad url", "relative/path"})
    void rejectsInvalidConfigurationBeforeHttp(String baseUrl) {
        properties.setBaseUrl(baseUrl);
        assertThat(failure(requestFor("first")).getCode()).isEqualTo(Code.INVALID_CONFIGURATION);
        server.verify();
    }

    @Test
    void classifiesMalformedJsonWithoutCopyingResponseToMessage() {
        server.expect(requestTo(ENDPOINT)).andRespond(withSuccess("private-data", MediaType.APPLICATION_JSON));
        ChatException error = failure(requestFor("first"));
        assertThat(error.getCode()).isEqualTo(Code.INVALID_RESPONSE);
        assertThat(error.getCause()).isNotNull();
        assertThat(error.getMessage()).doesNotContain("private-data");
        server.verify();
    }

    @Test
    void timeoutHasNoHttpStatus() {
        server.expect(requestTo(ENDPOINT)).andRespond(request -> {
            throw new SocketTimeoutException("timeout");
        });
        ChatException error = failure(requestFor("first"));
        assertThat(error.getCode()).isEqualTo(Code.PROVIDER_FAILURE);
        assertThat(error.getHttpStatus()).isNull();
        assertThat(error).hasCauseInstanceOf(ResourceAccessException.class);
        server.verify();
    }

    private ChatException failure(ChatRequest request) {
        return catchThrowableOfType(() -> client.chat(request), ChatException.class);
    }

    private ChatRequest requestFor(String modelId) {
        Context context = new Context();
        context.addMessage(new Message(MessageRole.USER, new TextContent("hello")));
        return new ChatRequest(modelId, context);
    }
}
