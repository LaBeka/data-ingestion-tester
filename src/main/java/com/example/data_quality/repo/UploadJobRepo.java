package com.example.data_quality.repo;

import com.example.data_quality.entity.UploadJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UploadJobRepo extends JpaRepository<UploadJob, UUID> {}