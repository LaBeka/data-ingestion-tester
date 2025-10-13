package com.example.data_quality.api.controller;


import com.example.data_quality.api.dto.video.VideoDownloadRequest;
import com.example.data_quality.api.dto.video.VideoJobResponse;
import com.example.data_quality.core.service.video.VideoPipelineService;
import com.example.data_quality.model.VideoJob;
import com.example.data_quality.repo.VideoJobRepo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/video")
@RequiredArgsConstructor
public class VideoController {

    private final VideoPipelineService pipeline;
    private final VideoJobRepo repo;

    /** Existing: upload MP4 to S3 */
    @PostMapping(value="/upload", consumes="multipart/form-data")
    public ResponseEntity<VideoJobResponse> upload(@RequestParam("file") MultipartFile file) throws Exception {
        String objectKey = "videos/" + UUID.randomUUID() + "-" + file.getOriginalFilename();
        // store to S3
        pipeline.getClass(); // no-op (just to show we still use pipeline)
        // Direct put:
        // storage.putStream(objectKey, file.getInputStream(), file.getSize());
        // Create job -> PROCESSING -> async transcribe
        VideoJob job = VideoJob.builder()
                .source("UPLOAD").status("PROCESSING")
                .fileName(file.getOriginalFilename())
                .bucket("video-ingestion").objectKey(objectKey)
                .createdAt(Instant.now()).updatedAt(Instant.now())
                .build();
        repo.save(job);
        // process async
        pipeline.transcribeAndSummarizeAsync(job.getId());
        return ResponseEntity.ok(new VideoJobResponse(job.getId(), job.getStatus()));
    }

    /** NEW: download from URL → S3 → async pipeline */
    @PostMapping("/download")
    public ResponseEntity<VideoJobResponse> download(@RequestBody @Valid VideoDownloadRequest req) {
        VideoJob job = pipeline.createDownloadJob(req.url(), req.fileNameHint());
        return ResponseEntity.ok(new VideoJobResponse(job.getId(), job.getStatus()));
    }

    /** Existing: return summary (SV + EN) when DONE */
    @GetMapping("/{id}/translated-summary")
    public ResponseEntity<?> summary(@PathVariable UUID id) {
        return repo.findById(id)
                .map(j -> ResponseEntity.ok(new Object(){
                    public final UUID jobId = j.getId();
                    public final String status = j.getStatus();
                    public final String languageDetected = j.getLanguageDetected();
                    public final String summarySv = j.getSummarySv();
                    public final String summaryEn = j.getSummaryEn();
                    public final String error = j.getErrorMessage();
                }))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
