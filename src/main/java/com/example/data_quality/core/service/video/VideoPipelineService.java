package com.example.data_quality.core.service.video;

import com.example.data_quality.entity.VideoJob;
import com.example.data_quality.repo.VideoJobRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VideoPipelineService {

    private final VideoJobRepo repo;
    private final S3StorageService storage;
    private final TranscriptionService transcription;   // defined below
    private final SummarizationService summarization;   // defined below

    /** ✅ Upload/Handles uploaded videos (via form POST). */
    public VideoJob createUploadJob(MultipartFile file) {
        try {
            String objectKey = "videos/" + UUID.randomUUID() + "-" + file.getOriginalFilename();

            // ✅ Upload to MinIO
            storage.putStream(objectKey, file.getInputStream(), file.getSize());

            // ✅ Create DB job record
            VideoJob job = VideoJob.builder()
                    .source("UPLOAD")
                    .status("PROCESSING")
                    .fileName(file.getOriginalFilename())
                    .bucket(storage.bucket())
                    .objectKey(objectKey)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();
            repo.save(job);

            // ✅ Trigger async transcription
            transcribeAndSummarizeAsync(job.getId());

            return job;

        } catch (Exception e) {
            VideoJob failed = new VideoJob();
            failed.setSource("UPLOAD");
            failed.setStatus("FAILED");
            failed.setErrorMessage("Upload failed: " + e.getMessage());
            failed.setCreatedAt(Instant.now());
            failed.setUpdatedAt(Instant.now());
            repo.save(failed);
            return failed;
        }
    }

    @Async
    public void transcribeAndSummarizeAsync(UUID jobId) {
        repo.findById(jobId).ifPresent(job -> {
            try {
                var tr = transcription.transcribeFromS3(job.getBucket(), job.getObjectKey());
                job.setTranscriptText(tr.text());
                //job.setTranscriptJson(tr.json());               // optional: segments JSON
                job.setLanguageDetected(tr.languageCode());     // e.g., "sv"
                repo.save(job);

                var summaries = summarization.makeSummaries(tr.text(), tr.languageCode());

                job.setSummarySv(summaries.sv());
                job.setSummaryEn(summaries.en());
                job.setStatus("DONE");
                job.setUpdatedAt(Instant.now());
                repo.save(job);
            } catch (Exception ex) {
                job.setStatus("FAILED");
                job.setErrorMessage("Pipeline error: " + ex.getMessage());
                job.setUpdatedAt(Instant.now());
                repo.save(job);
            }
        });
    }

    /** 1) Create job, 2) stream download to S3, 3) async: transcribe + summarize */
    public VideoJob createDownloadJob(String url, String fileNameHint) {
        String objectKey = "videos/" + UUID.randomUUID() + (fileNameHint != null ? "-" + fileNameHint : "") + ".mp4";
        VideoJob job = VideoJob.builder()
                .source("DOWNLOAD").status("PENDING")
                .fileName(fileNameHint)
                .bucket(storage.bucket()).objectKey(objectKey)
                .createdAt(Instant.now()).updatedAt(Instant.now())
                .build();
        job = repo.save(job);

        // stream download sync, then kick async processing
        try {
            URL u = new URL(url);
            HttpURLConnection conn = (HttpURLConnection) u.openConnection();
            conn.setRequestProperty("User-Agent", "DQ-Video-Ingest/1.0");
            conn.setConnectTimeout(30_000);
            conn.setReadTimeout(60_000);
            conn.connect();
            long contentLength = conn.getContentLengthLong(); // may be -1
            try (InputStream in = conn.getInputStream()) {
                storage.putStream(job.getObjectKey(), in, contentLength);
            }
            job.setStatus("PROCESSING");
            job.setUpdatedAt(Instant.now());
            repo.save(job);

            // async: transcribe + summarize
            transcribeAndSummarizeAsync(job.getId());

        } catch (Exception e) {
            job.setStatus("FAILED");
            job.setErrorMessage("Download failed: " + e.getMessage());
            job.setUpdatedAt(Instant.now());
            repo.save(job);
        }
        return job;
    }
}
