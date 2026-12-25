package com.foundation.ai.llm.provider.openai;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName: OpenAiProperties
 * @description: OpenAI兼容模型服务配置
 * @author: zhangqz
 * @date: 2026/9/6
 */
@ConfigurationProperties(prefix = "ai.llm.openai")
public class OpenAiProperties {

    /**
     * OpenAI兼容接口基础地址
     */
    private String baseUrl;

    /**
     * API密钥
     */
    private String apiKey;

    /**
     * 配置的聊天模型
     */
    private List<ModelProperties> models = new ArrayList<>();

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public List<ModelProperties> getModels() {
        return models;
    }

    public void setModels(List<ModelProperties> models) {
        this.models = models;
    }

    public static class ModelProperties {

        private String modelId;

        /** 服务端接收的模型名，默认使用 modelId。 */
        private String remoteModel;

        /** 配置后独立使用该地址和凭据。 */
        private Endpoint endpoint;

        public String getRemoteModel() {
            return remoteModel;
        }

        public void setRemoteModel(String remoteModel) {
            this.remoteModel = remoteModel;
        }

        public Endpoint getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(Endpoint endpoint) {
            this.endpoint = endpoint;
        }

        public String getModelId() {
            return modelId;
        }

        public void setModelId(String modelId) {
            this.modelId = modelId;
        }
    }

    public static class Endpoint {

        private String baseUrl;
        private String apiKey;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }
    }
}
