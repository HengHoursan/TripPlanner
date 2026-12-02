package com.example.fileservice.controller;

import com.example.common.config.MinioProperties;
import com.example.common.dto.ApiResponse;
import com.example.common.dto.UserSummaryDTO;
import com.example.common.security.SecurityUtils;
import io.minio.BucketExistsArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Foundation Connectivity & Health Ping Controller.
 * Verifies Gateway routing, MinIO S3 connectivity, and Keycloak JWT validation.
 */
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FilePingController {

    private final MinioClient minioClient;
    private final MinioProperties minioProperties;

    @GetMapping("/ping")
    public ResponseEntity<ApiResponse<Map<String, Object>>> ping() {
        UserSummaryDTO user = SecurityUtils.getCurrentUser().orElse(null);
        boolean bucketReady = false;
        try {
            bucketReady = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(minioProperties.getBucketName()).build()
            );
        } catch (Exception ignored) {}

        Map<String, Object> data = Map.of(
                "service", "trip-file-service",
                "status", "UP",
                "minioBucket", minioProperties.getBucketName(),
                "minioBucketReady", bucketReady,
                "authenticatedUser", user != null ? user : "Anonymous"
        );
        return ResponseEntity.ok(ApiResponse.success(data, "trip-file-service is healthy"));
    }
}
