package org.test.esdp.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.impl.FileStorageServiceImpl;
import org.test.esdp.service.impl.LocalObjectStorage;

import java.nio.file.Path;

@TestConfiguration
class LocalFileStorageTestConfig {

    @Bean
    FileStorageService fileStorageService(MessageSource messageSource, @Value("${app.upload-dir}") String uploadDir) {
        return new FileStorageServiceImpl(messageSource, new LocalObjectStorage(Path.of(uploadDir)));
    }
}
