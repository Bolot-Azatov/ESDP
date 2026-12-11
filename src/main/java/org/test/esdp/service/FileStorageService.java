package org.test.esdp.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    String save(MultipartFile file, String folder);

    void delete(String path);
}
