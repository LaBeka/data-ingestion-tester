package com.example.data_quality.core.service.video;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GptSummarizationService implements SummarizationService{

    @Value("${ai.gpt.apiBaseUrl}")
    String gptUrl;

    @Value("${ai.gpt.apiKey:}")
    String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public Summaries makeSummaries(String transcriptText, String langCode) throws Exception {
        System.out.println("**********************************************************************************************************************************************************************************************************");
        System.out.printf("Calling GPT API at {%s} with key length {%s}", gptUrl, apiKey.length());;

        // PROMPT 1: Summarize in Swedish, remove filler, keep structure (bullets + code topics)
        String promptSv = """
              Sammanfatta följande föreläsning på svenska. 
              Ta bort utfyllnadsord och sidospår. 
              Fokusera på nyckelkoncept, API:er, kodexempel, och steg-för-steg-instruktioner.
              Om lämpligt, strukturera med rubriker och punkter.
        
              TEXT:
              %s
        """.formatted(transcriptText);

        // PROMPT 2: Summarize in English (translated)
        String promptEn = """
              Summarize the lecture in clear English.
              Remove filler, keep only essential instructional content, include any code topics.
              Structure with concise headings and bullet points.
        
              TEXT:
              %s
        """.formatted(transcriptText);

        // === Call GPT for Swedish summary ===
        String summarySv = callGptApi(promptSv);

        // === Call GPT for English summary ===
        String summaryEn = callGptApi(promptEn);

        // TODO: call your LLM (OpenAI/other). For now return dummy text:
        return new Summaries(summarySv, summaryEn);
    }

    private String callGptApi(String prompt) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = Map.of(
                "model", "gpt-4o-mini",
                "messages", new Object[]{
                        Map.of("role", "system", "content", "You are a precise summarizer."),
                        Map.of("role", "user", "content", prompt)
                },
                "temperature", 0.3
        );

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        int retries = 3;
        while (retries-- > 0) {
            try {
                ResponseEntity<Map> response = restTemplate.postForEntity(gptUrl, entity, Map.class);
                var choices = (List<Map<String, Object>>) response.getBody().get("choices");
                Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
                return (String) msg.get("content");
            } catch (HttpClientErrorException.TooManyRequests e) {
                System.err.println("⚠️ Rate limit hit. Retrying in 5s...");
                Thread.sleep(5000);
            } catch (RuntimeException e){
                throw new RuntimeException("Failed after 3 retries" + "No choices returned from GPT API");
            }
        }
        return null;

//        ResponseEntity<Map> response = restTemplate.postForEntity(gptUrl, entity, Map.class);
//
//        var choices = (java.util.List<Map<String, Object>>) response.getBody().get("choices");
//        if (choices == null || choices.isEmpty()) {
//            throw new RuntimeException("No choices returned from GPT API");
//        }
//
//        Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
//        return (String) msg.get("content");
    }
}
