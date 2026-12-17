package org.test.esdp.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

public interface FileStorageService {

    String save(MultipartFile file, String folder);

    void delete(String path);
    Optional<Resource> load(String path);

    int createMissingVariants(String path);
}
