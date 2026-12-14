package org.test.esdp.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.test.esdp.service.ObjectStorage;
import org.test.esdp.service.impl.LocalObjectStorage;
import org.test.esdp.service.impl.MinioObjectStorage;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

@Configuration
public class StorageConfig {

    @Bean
    public ObjectStorage objectStorage(
            @Value("${app.upload-dir}") String uploadDir,
            @Value("${app.storage.minio.endpoint:}") String endpoint,
            @Value("${app.storage.minio.access-key:}") String accessKey,
            @Value("${app.storage.minio.secret-key:}") String secretKey,
            @Value("${app.storage.minio.bucket:esdp-uploads}") String bucket
    ) {
        if (endpoint == null || endpoint.isBlank()) {
            return new LocalObjectStorage(Path.of(uploadDir));
        }

        if (accessKey == null || accessKey.isBlank() || secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException(
                    "Задан MINIO_ENDPOINT, но не заданы MINIO_ACCESS_KEY или MINIO_SECRET_KEY");
        }

        MinioClient client = MinioClient.builder()
                .endpoint(endpoint.trim())
                .credentials(accessKey.trim(), secretKey.trim())
                .build();
        client.setTimeout(
                TimeUnit.SECONDS.toMillis(5),
                TimeUnit.SECONDS.toMillis(60),
                TimeUnit.SECONDS.toMillis(60)
        );

        return new MinioObjectStorage(client, endpoint.trim(), bucket.trim());
    }
}
