package org.test.esdp.service.impl;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.MinioException;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.test.esdp.service.ObjectStorage;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.Optional;

public class MinioObjectStorage implements ObjectStorage {

    private final MinioClient client;
    private final String bucket;
    private final String endpoint;
    private volatile boolean bucketReady;

    public MinioObjectStorage(MinioClient client, String endpoint, String bucket) {
        this.client = client;
        this.endpoint = endpoint;
        this.bucket = bucket;
    }

    @Override
    public void prepare() throws IOException {
        try {
            boolean found = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!found) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            bucketReady = true;
        } catch (MinioException | GeneralSecurityException e) {
            throw new IOException("MinIO: не удалось подготовить бакет " + bucket, e);
        }
    }

    @Override
    public void put(String key, InputStream data, long size, String contentType) throws IOException {
        if (!bucketReady) {
            prepare();
        }
        try {
            client.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .stream(data, size, -1)
                    .contentType(contentType)
                    .build());
        } catch (MinioException | GeneralSecurityException e) {
            throw new IOException("MinIO: не удалось сохранить файл", e);
        }
    }

    @Override
    public Optional<Resource> get(String key) throws IOException {
        try {
            GetObjectResponse response = client.getObject(GetObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .build());
            long length = contentLength(response);
            if (length < 0) {
                return Optional.of(new InputStreamResource(response));
            }
            return Optional.of(new StoredFileResource(response, length));
        } catch (ErrorResponseException e) {
            if (isMissing(e)) {
                return Optional.empty();
            }
            throw new IOException("MinIO: не удалось прочитать файл", e);
        } catch (MinioException | GeneralSecurityException e) {
            throw new IOException("MinIO: не удалось прочитать файл", e);
        }
    }

    @Override
    public boolean exists(String key) throws IOException {
        try {
            client.statObject(StatObjectArgs.builder().bucket(bucket).object(key).build());
            return true;
        } catch (ErrorResponseException e) {
            if (isMissing(e)) {
                return false;
            }
            throw new IOException("MinIO: не удалось проверить файл", e);
        } catch (MinioException | GeneralSecurityException e) {
            throw new IOException("MinIO: не удалось проверить файл", e);
        }
    }

    @Override
    public void delete(String key) throws IOException {
        try {
            client.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .build());
        } catch (MinioException | GeneralSecurityException e) {
            throw new IOException("MinIO: не удалось удалить файл", e);
        }
    }

    @Override
    public boolean isRemote() {
        return true;
    }

    @Override
    public String describe() {
        return "MinIO " + endpoint + ", бакет " + bucket;
    }

    private static boolean isMissing(ErrorResponseException e) {
        String code = e.errorResponse() == null ? null : e.errorResponse().code();
        return "NoSuchKey".equals(code) || "NoSuchObject".equals(code) || "NoSuchBucket".equals(code);
    }

    private static long contentLength(GetObjectResponse response) {
        String header = response.headers().get("Content-Length");
        if (header == null) {
            return -1;
        }
        try {
            return Long.parseLong(header);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static class StoredFileResource extends InputStreamResource {

        private final long length;

        StoredFileResource(InputStream stream, long length) {
            super(stream);
            this.length = length;
        }

        @Override
        public long contentLength() {
            return length;
        }
    }
}
