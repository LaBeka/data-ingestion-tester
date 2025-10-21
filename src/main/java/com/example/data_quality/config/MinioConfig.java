package com.example.data_quality.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class MinioConfig {

    @Value("${storage.s3.endpoint}")
    String endpoint;

    @Value("${storage.s3.accessKey}")
    String accessKey;

    @Value("${storage.s3.secretKey}")
    String secretKey;

    @Value("${storage.s3.bucket}")
    String bucket;

    @Value("${storage.s3.secure:false}")
    boolean secure;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }

    //🎯🎯🎯Spring automatically runs the ApplicationRunner method during startup 🎯
    @Bean
    public ApplicationRunner ensureBucket(MinioClient client) throws Exception {
        return args -> {
            boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if(!exists) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                System.out.printf("Created missing bucket '{%s}'", bucket);
            } else {
                System.out.printf("Bucket '{%s}' already exists", bucket);
            }
        };
//        try{
//            MinioClient tempClient = minioClient(); 🌀🌀🌀🌀🌀 CAUSED circular reference AND GOT MANY MISMATCHES
//            boolean exists = tempClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
//            if (!exists) {
//                tempClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
//                System.out.printf("Created missing bucket '{%s}'", bucket);
//            } else {
//                System.out.printf("Bucket '{%s}' already exists", bucket);
//            }
//        } catch (Exception e){
//            System.out.printf("Error ensuring bucket {%s}: {%s}", bucket, e.getMessage());
//
//        }
    }
}
