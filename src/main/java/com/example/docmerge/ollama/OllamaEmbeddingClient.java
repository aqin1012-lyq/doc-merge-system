package com.example.docmerge.ollama;

import com.example.docmerge.llm.EmbeddingClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.ollama.enabled", havingValue = "true", matchIfMissing = true)
public class OllamaEmbeddingClient implements EmbeddingClient {
    private final WebClient webClient;
    private final OllamaProperties properties;

    public OllamaEmbeddingClient(WebClient ollamaWebClient, OllamaProperties properties) {
        this.webClient = ollamaWebClient;
        this.properties = properties;
    }

    @Override
    public double[] embed(String text) {
        OllamaEmbeddingResponse response = webClient.post()
                .uri("/api/embed")
                .bodyValue(new OllamaEmbeddingRequest(properties.getEmbeddingModel(), text))
                .retrieve()
                .bodyToMono(OllamaEmbeddingResponse.class)
                .block(Duration.ofSeconds(properties.getTimeoutSeconds()));

        if (response == null || response.getEmbeddings() == null || response.getEmbeddings().isEmpty()) {
            return new double[0];
        }
        List<Double> values = response.getEmbeddings();
        double[] arr = new double[values.size()];
        for (int i = 0; i < values.size(); i++) arr[i] = values.get(i);
        return arr;
    }
}
