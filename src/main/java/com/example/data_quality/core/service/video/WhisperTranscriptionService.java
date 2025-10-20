package com.example.data_quality.core.service.video;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import okio.BufferedSink;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class WhisperTranscriptionService implements TranscriptionService {

    private final MinioClient minio;
    private final S3StorageService storage;

    @Value("${ai.whisper.apiBaseUrl}")
    String whisperUrl;

    @Value("${ai.whisper.apiKey:}")
    String apiKey;

    @Override
    public Result transcribeFromS3(String bucket, String objectKey) throws Exception {
        // 1) get stream from MinIO
        try (InputStream in = minio.getObject(GetObjectArgs.builder().bucket(bucket).object(objectKey).build())) {
            // 2) send to your STT provider (pseudocode)
            //    - using multipart/form-data with 'file' = stream
            //    - response contains transcript text + language
            // NOTE: Implement with OkHttp or WebClient. Below, a placeholder:
            String transcriptText = SpeechToTextApi.callWhisper(whisperUrl, apiKey, in, "audio/mp4");
//            String transcriptJson = null;  // optional segments JSON
            String lang = "sv";            // infer from provider result if available
            return new Result(transcriptText, null, lang);
        }
    }

    // no need of injection of OkHttp in pom.xml, because That means MinIO SDK is pulling in OkHttp transitively.
    static class SpeechToTextApi {
        static String callWhisper(String url, String apiKey, InputStream input, String contentType) throws IOException {
            // TODO: real HTTP call; return transcript
            OkHttpClient client = new OkHttpClient();

            RequestBody fileBody = new RequestBody() {
                @Nullable
                @Override
                public MediaType contentType() {
                    return MediaType.parse(contentType);
                }

                @Override
                public void writeTo(@NotNull BufferedSink bufferedSink) throws IOException {
                    input.transferTo(bufferedSink.outputStream());
                }
            };
            MultipartBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("file", "audio.mp4", fileBody)
                    .addFormDataPart("model", "whisper-1")
                    .build();
            Request request = new Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer" + apiKey)
                    .post(requestBody)
                    .build();

            try (Response response = client.newCall(request).execute()){
                if(!response.isSuccessful()){
                    throw new IOException("Whisper API failed: " + response.code() + " " + response.message() + "\n" + response.body().string());
                }

                String json = response.body().string();
                var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                var node = mapper.readTree(json);
                return node.get("text").asText();
            }

        }
    }
}
