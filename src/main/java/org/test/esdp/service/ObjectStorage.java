package org.test.esdp.service;

import org.springframework.core.io.Resource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

public interface ObjectStorage {

    void prepare() throws IOException;

    void put(String key, InputStream data, long size, String contentType) throws IOException;

    Optional<Resource> get(String key) throws IOException;

    boolean exists(String key) throws IOException;

    void delete(String key) throws IOException;

    boolean isRemote();

    String describe();
}
