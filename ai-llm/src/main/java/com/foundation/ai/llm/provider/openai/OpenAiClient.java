package com.foundation.ai.llm.provider.openai;

import com.foundation.ai.llm.exception.ChatException;
import com.foundation.ai.llm.exception.ChatException.Code;
import com.foundation.ai.llm.provider.openai.dto.OpenAiChatRequest;
import com.foundation.ai.llm.provider.openai.dto.OpenAiChatResponse;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.UnknownContentTypeException;

import java.net.URI;

/**
 * @ClassName: OpenAiClient
 * @description: OpenAI兼容接口HTTP客户端，负责与外部模型服务进行通信
 * @author: zhangqz
 * @date: 2026/9/6
 */
public class OpenAiClient {

    private final RestTemplate restTemplate;

    private final OpenAiProperties properties;

    public OpenAiClient(RestTemplate restTemplate, OpenAiProperties properties) {

        if (restTemplate == null) {
            throw new IllegalArgumentException(
                    "RestTemplate must not be null"
            );
        }

        if (properties == null) {
            throw new IllegalArgumentException(
                    "OpenAiProperties must not be null"
            );
        }

        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    /** 为独立服务创建客户端。自定义客户端可覆盖该方法保留其专用行为。 */
    protected OpenAiClient forEndpoint(OpenAiProperties.Endpoint endpoint) {
        OpenAiProperties scoped = new OpenAiProperties();
        scoped.setBaseUrl(endpoint.getBaseUrl());
        scoped.setApiKey(endpoint.getApiKey());
        return new OpenAiClient(restTemplate, scoped);
    }

    public OpenAiChatResponse chat(OpenAiChatRequest request) {

        if (request == null) {
            throw new ChatException(Code.INVALID_REQUEST, "OpenAI request must not be null");
        }
        String url = buildChatUrl();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (StringUtils.hasText(properties.getApiKey())) {
            headers.setBearerAuth(properties.getApiKey());
        }
        HttpEntity<OpenAiChatRequest> entity = new HttpEntity<>(request, headers);
        try {
            return restTemplate.postForObject(url, entity, OpenAiChatResponse.class);
        } catch (RestClientResponseException ex) {
            int status = ex.getRawStatusCode();
            throw new ChatException(Code.PROVIDER_FAILURE, "OpenAI HTTP error " + status, status, ex);
        } catch (RestClientException ex) {
            if (ex instanceof UnknownContentTypeException || ex.contains(HttpMessageNotReadableException.class)) {
                throw new ChatException(Code.INVALID_RESPONSE, "Cannot decode OpenAI response", ex);
            }
            throw new ChatException(Code.PROVIDER_FAILURE, "OpenAI request failed", ex);
        }
    }

    private String buildChatUrl() {
        String baseUrl = properties.getBaseUrl();

        if (!StringUtils.hasText(baseUrl)) {
            throw new ChatException(Code.INVALID_CONFIGURATION, "OpenAI baseUrl is required");
        }

        try {
            URI uri = URI.create(baseUrl);
            if (uri.getHost() == null || uri.getRawQuery() != null || uri.getRawFragment() != null
                    || !("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))) {
                throw new ChatException(Code.INVALID_CONFIGURATION, "Invalid OpenAI baseUrl");
            }
        } catch (IllegalArgumentException ex) {
            throw new ChatException(Code.INVALID_CONFIGURATION, "Invalid OpenAI baseUrl", ex);
        }

        if (baseUrl.endsWith("/")) {
            return baseUrl + "chat/completions";
        }

        return baseUrl + "/chat/completions";
    }
}
