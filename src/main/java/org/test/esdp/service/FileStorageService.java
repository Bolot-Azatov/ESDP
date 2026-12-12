package org.test.esdp.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

public interface FileStorageService {

    String save(MultipartFile file, String folder);

    Optional<Resource> load(String path);
}
