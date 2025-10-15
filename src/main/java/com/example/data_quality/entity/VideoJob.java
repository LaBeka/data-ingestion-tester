package com.example.data_quality.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="video_job")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class VideoJob {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "source", nullable = false)
    private String source;   // UPLOAD | DOWNLOAD

    @Column(name = "status", nullable = false)
    private String status;   // PENDING | PROCESSING | DONE | FAILED

    @Column(name = "file_name")
    private String fileName;

    @Column(name="bucket", nullable = false)
    private String bucket;

    @Column(name="object_key", nullable = false)
    private String objectKey;

    @Column(name="language_detected")
    private String languageDetected;

    @Column(name="transcript_json", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private JsonNode transcriptJson; // optional

    @Column(name="transcript_text")
    @Lob private String transcriptText;

    @Column(name="summary_sv")
    @Lob private String summarySv;

    @Column(name="summary_en")
    @Lob private String summaryEn;

    @Column(name="error_message")
    @Lob private String errorMessage;

    @Column(name="created_at", nullable = false)
    private Instant createdAt;

    @Column(name="updated_at", nullable = false)
    private Instant updatedAt;
}
