package com.example.data_quality.core.service.video;

public interface SummarizationService {
    record Summaries(String sv, String en) {}
    Summaries makeSummaries(String transcriptText, String langCode) throws Exception;
}
