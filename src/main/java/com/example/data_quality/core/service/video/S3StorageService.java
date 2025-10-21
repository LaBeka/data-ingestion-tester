package com.example.data_quality.core.service.video;

import io.minio.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class S3StorageService {

    private final MinioClient client;

    @Value("${storage.s3.bucket}")
    private String bucket;

    /** Streams an InputStream to S3/MinIO (unknown length allowed with partSize). */
    public void putStream(String objectKey, InputStream in, long size) throws Exception {
        // size can be -1 if unknown; partSize is required for unknown
        long partSize = size > 0 ? -1 : 10 * 1024 * 1024; // 10MB parts for unknown size
        PutObjectArgs.Builder b = PutObjectArgs.builder()
                .bucket(bucket)
                .object(objectKey)
                .stream(in, size, partSize)
                .contentType("video/mp4");
        client.putObject(b.build());
    }

    public String bucket() { return bucket; }
}
