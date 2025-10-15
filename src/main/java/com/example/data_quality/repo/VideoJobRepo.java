package com.example.data_quality.repo;

import com.example.data_quality.entity.VideoJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VideoJobRepo extends JpaRepository<VideoJob, UUID> {
}
