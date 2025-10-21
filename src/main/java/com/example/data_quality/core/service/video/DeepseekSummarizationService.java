package com.example.data_quality.core.service.video;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Profile("deepseek")
@Service
@RequiredArgsConstructor
public class DeepseekSummarizationService implements SummarizationService {

    @Value("${ai.deepseek.apiBaseUrl}")
    String deepseekUrl;

    @Value("${ai.deepseek.apiKey:}")
    String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public Summaries makeSummaries(String transcriptText, String langCode) throws Exception {
        // 1️⃣ Swedish concise version
        String promptSv = """
            Sammanfatta följande text på svenska.
            Ta bort onödiga ord, upprepningar och småprat.
            Behåll endast viktiga punkter, fakta och logiska steg.
            Strukturera som korta meningar eller punktlista.

            TEXT:
            %s
        """.formatted(transcriptText);

        // 2️⃣ English concise version
        String promptEn = """
            Summarize the following text in clear English.
            Remove filler and repetition; keep only key points and actions.
            Use concise sentences or bullet points.

            TEXT:
            %s
        """.formatted(transcriptText);

        String summarySv = callDeepSeek(promptSv);
        String summaryEn = callDeepSeek(promptEn);

        return new Summaries(summarySv, summaryEn);
    }

    private String callDeepSeek(String prompt) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = Map.of(
                "model", "deepseek-chat",  // or deepseek-coder, deepseek-r1, etc.
                "messages", List.of(
                        Map.of("role", "system", "content", "You are a precise summarizer."),
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.3
        );

        ResponseEntity<Map> response =
                restTemplate.postForEntity(deepseekUrl, new HttpEntity<>(body, headers), Map.class);

        var choices = (List<Map<String, Object>>) response.getBody().get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new RuntimeException("No choices returned from DeepSeek");
        }

        Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
        return (String) msg.get("content");
    }
}
