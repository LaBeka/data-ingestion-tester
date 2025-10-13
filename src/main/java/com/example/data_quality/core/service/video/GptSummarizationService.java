package com.example.data_quality.core.service.video;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GptSummarizationService implements SummarizationService{

    @Value("${ai.gpt.apiBaseUrl}")
    String gptUrl;

    @Value("${ai.gpt.apiKey:}")
    String apiKey;

    @Override
    public Summaries makeSummaries(String transcriptText, String langCode) throws Exception {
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

        // TODO: call your LLM (OpenAI/other). For now return dummy text:
        String sv = "• Kort svensk sammanfattning…\n• Viktiga punkter…";
        String en = "• Short English summary…\n• Key points…";
        return new Summaries(sv, en);
    }
}
