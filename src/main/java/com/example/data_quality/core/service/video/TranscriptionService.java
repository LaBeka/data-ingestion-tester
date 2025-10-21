package com.example.data_quality.core.service.video;

public interface TranscriptionService {

    record Result(String text, String json, String languageCode) {}
    Result transcribeFromS3(String bucket, String objectKey) throws Exception;
}
