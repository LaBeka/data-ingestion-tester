package com.example.data_quality.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AiConfigTest {

    @Value("${ai.gpt.apiKey:}")
    String apiKey;

    @PostConstruct
    public void logApiKeyStatus() {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("⚠️ No OpenAI API key found — GPT & Whisper disabled.");
        } else {
            log.info("✅ OpenAI API key detected (length: {})", apiKey.length());
        }
    }
}

