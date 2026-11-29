package com.medibook.backend;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    private final RestClient client = RestClient.create("https://generativelanguage.googleapis.com");
    private final String apiKey;
    private final String model;

    public GeminiService(@Value("${medibook.gemini.api-key:}") String apiKey,
                         @Value("${medibook.gemini.model}") String model) {
        this.apiKey = apiKey;
        this.model = model;
    }

    // Text only (used by the symptom checker)
    public String ask(String systemText, String userText) {
        return generate(systemText, List.of(Map.of("text", userText)));
    }

    // Text plus an image (used by the report reader)
    public String askWithImage(String systemText, String userText, String mimeType, String base64) {
        return generate(systemText, List.of(
                Map.of("inlineData", Map.of("mimeType", mimeType, "data", base64)),
                Map.of("text", userText)));
    }

    private String generate(String systemText, List<?> parts) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "AI is not configured on the server");
        }
        Map<String, Object> system = Map.of("parts", List.of(Map.of("text", systemText)));
        Map<String, Object> content = Map.of("parts", parts);
        Map<String, Object> body = Map.of("systemInstruction", system, "contents", List.of(content));

        int[] waitsMs = {1000, 2500};
        for (int attempt = 0; ; attempt++) {
            try {
                Map<?, ?> res = client.post()
                        .uri("/v1beta/models/{m}:generateContent", model)
                        .header("x-goog-api-key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(Map.class);
                return extractText(res);
            } catch (RestClientResponseException e) {
                int code = e.getStatusCode().value();
                log.error("Gemini error {} (attempt {}): {}", code, attempt + 1, e.getResponseBodyAsString());
                if ((code == 503 || code == 429) && attempt < waitsMs.length) {
                    try {
                        Thread.sleep(waitsMs[attempt]);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                                "Request was interrupted");
                    }
                    continue;
                }
                if (code == 429 || code == 503) {
                    throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                            "AI is busy right now. Please try again in a minute");
                }
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI service error");
            } catch (ResourceAccessException e) {
                log.error("Cannot reach Gemini", e);
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cannot reach the AI service");
            }
        }
    }

    private String extractText(Map<?, ?> res) {
        try {
            List<?> candidates = (List<?>) res.get("candidates");
            Map<?, ?> content = (Map<?, ?>) ((Map<?, ?>) candidates.get(0)).get("content");
            StringBuilder sb = new StringBuilder();
            for (Object part : (List<?>) content.get("parts")) {
                Object text = ((Map<?, ?>) part).get("text");
                if (text != null) {
                    sb.append(text);
                }
            }
            return sb.toString();
        } catch (RuntimeException e) {
            log.error("Unexpected Gemini response: {}", res);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI could not answer this");
        }
    }
}