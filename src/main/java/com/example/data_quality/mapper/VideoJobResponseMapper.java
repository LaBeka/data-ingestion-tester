package com.example.data_quality.mapper;

import com.example.data_quality.dto.video.VideoJobResponse;
import com.example.data_quality.entity.VideoJob;

public class VideoJobResponseMapper {

    public static VideoJobResponse from(VideoJob job) {
        return new VideoJobResponse(
                job.getId(),
                job.getStatus(),
                job.getFileName(),
                job.getBucket(),
                job.getObjectKey(),
                job.getErrorMessage(),
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
    }
}