package com.taxibooking.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Airport RAG service — loads airports.txt into a vector store on startup,
 * then retrieves the most relevant airport entries for a given user query.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AirportRagService {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    private final List<AirportEntry> allAirports = new ArrayList<>();

    @PostConstruct
    public void init() {
        try {
            ClassPathResource resource = new ClassPathResource("airports.txt");
            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                int count = 0;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    // Format: name\tcode\tcity\taliases
                    String[] parts = line.split("\t");
                    if (parts.length < 4) continue;

                    AirportEntry entry = new AirportEntry(parts[0], parts[1], parts[2], parts[3]);
                    allAirports.add(entry);

                    // Build searchable text: combine all fields for embedding
                    String docText = String.format("机场名称：%s，机场代码：%s，所在城市：%s，常用简称：%s",
                        entry.fullName, entry.code, entry.city, entry.aliases);

                    TextSegment segment = TextSegment.from(docText);
                    Embedding embedding = embeddingModel.embed(segment).content();
                    embeddingStore.add(embedding, segment);

                    count++;
                }
                log.info("机场知识库初始化完成，共加载 {} 个机场", count);
            }
        } catch (Exception e) {
            log.error("机场知识库初始化失败，将使用关键词匹配降级方案", e);
        }
    }

    /**
     * Search for relevant airport information given a user query.
     * Returns formatted context string for injection into LLM prompt.
     */
    public String searchRelevant(String query, int maxResults) {
        List<String> results = new ArrayList<>();

        try {
            Embedding queryEmbedding = embeddingModel.embed(query).content();
            EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .maxResults(maxResults)
                .minScore(0.5)
                .build();
            EmbeddingSearchResult<TextSegment> searchResult = embeddingStore.search(searchRequest);

            for (EmbeddingMatch<TextSegment> match : searchResult.matches()) {
                results.add(match.embedded().text());
            }
        } catch (Exception e) {
            log.warn("向量检索失败，使用关键词匹配降级: {}", e.getMessage());
            return keywordFallback(query, maxResults);
        }

        if (results.isEmpty()) {
            return keywordFallback(query, maxResults);
        }

        return String.join("\n", results);
    }

    /**
     * Keyword-based fallback when vector search is unavailable.
     */
    private String keywordFallback(String query, int maxResults) {
        return allAirports.stream()
            .filter(a -> containsAny(query, a.allSearchableTokens()))
            .limit(maxResults)
            .map(a -> String.format("机场名称：%s，机场代码：%s，所在城市：%s，常用简称：%s",
                a.fullName, a.code, a.city, a.aliases))
            .collect(Collectors.joining("\n"));
    }

    private boolean containsAny(String query, String[] tokens) {
        for (String token : tokens) {
            if (query.contains(token)) return true;
        }
        return false;
    }

    public record AirportEntry(String fullName, String code, String city, String aliases) {
        public String[] allSearchableTokens() {
            return aliases.split(",");
        }
    }
}
