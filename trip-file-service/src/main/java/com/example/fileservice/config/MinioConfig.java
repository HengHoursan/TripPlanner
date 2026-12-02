package com.example.fileservice.config;

import com.example.common.config.MinioProperties;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Service-level MinIO bucket initialization.
 * Note: MinioClient bean and MinioProperties are automatically provided via
 * Dependency Injection (DI) from common-lib-service's CommonMinioConfig.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class MinioConfig {

    private final MinioProperties minioProperties;

    @Bean
    public CommandLineRunner initBucket(MinioClient minioClient) {
        return args -> {
            try {
                String bucket = minioProperties.getBucketName();
                boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
                if (!found) {
                    minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                    log.info("Successfully created default MinIO bucket: {}", bucket);
                } else {
                    log.info("MinIO bucket '{}' already exists.", bucket);
                }
            } catch (Exception e) {
                log.warn("MinIO auto-bucket check skipped: {}", e.getMessage());
            }
        };
    }
}
