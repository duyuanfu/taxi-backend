package com.taxibooking.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class LangChain4jConfig {

    @Value("${langchain4j.open-ai.chat-model.api-key}")
    private String chatApiKey;

    @Value("${langchain4j.open-ai.chat-model.model-name}")
    private String chatModelName;

    @Value("${langchain4j.open-ai.chat-model.base-url}")
    private String chatBaseUrl;

    @Value("${langchain4j.open-ai.chat-model.max-tokens:1024}")
    private Integer maxTokens;

    @Value("${langchain4j.open-ai.chat-model.temperature:0.1}")
    private Double temperature;

    @Value("${langchain4j.open-ai.embedding-model.api-key}")
    private String embedApiKey;

    @Value("${langchain4j.open-ai.embedding-model.model-name:text-embedding-v2}")
    private String embedModelName;

    @Value("${langchain4j.open-ai.embedding-model.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1}")
    private String embedBaseUrl;

    @Bean
    public ChatModel openAiChatModel() {
        return OpenAiChatModel.builder()
            .apiKey(chatApiKey)
            .modelName(chatModelName)
            .baseUrl(chatBaseUrl)
            .maxTokens(maxTokens)
            .temperature(temperature)
            .timeout(Duration.ofSeconds(30))
            .build();
    }

    @Bean
    public EmbeddingModel openAiEmbeddingModel() {
        return OpenAiEmbeddingModel.builder()
            .apiKey(embedApiKey)
            .modelName(embedModelName)
            .baseUrl(embedBaseUrl)
            .timeout(Duration.ofSeconds(30))
            .build();
    }

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }

    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        return memoryId -> MessageWindowChatMemory.withMaxMessages(10);
    }

    /**
     * Functional interface so Spring doesn't try to inject ChatMemory beans directly.
     */
    @FunctionalInterface
    public interface ChatMemoryProvider {
        ChatMemory get(Object memoryId);
    }
}
