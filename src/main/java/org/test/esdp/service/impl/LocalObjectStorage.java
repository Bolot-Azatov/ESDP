package org.test.esdp.service.impl;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.test.esdp.service.ObjectStorage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Optional;

public class LocalObjectStorage implements ObjectStorage {

    private final Path base;

    public LocalObjectStorage(Path base) {
        this.base = base.toAbsolutePath().normalize();
    }

    @Override
    public void prepare() throws IOException {
        Files.createDirectories(base);
    }

    @Override
    public void put(String key, InputStream data, long size, String contentType) throws IOException {
        Path target = resolve(key);
        Files.createDirectories(target.getParent());
        if (!target.getParent().toRealPath().startsWith(base.toRealPath())
                || Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Недопустимый путь файла");
        }
        Files.copy(data, target);
    }

    @Override
    public Optional<Resource> get(String key) throws IOException {
        Path file = resolve(key);
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        return Optional.of(new FileSystemResource(file));
    }

    @Override
    public boolean exists(String key) throws IOException {
        return Files.isRegularFile(resolve(key));
    }

    @Override
    public void delete(String key) throws IOException {
        Path target = resolve(key);
        if (!Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }
        if (Files.isSymbolicLink(target) ||
                !target.getParent().toRealPath().startsWith(base.toRealPath())) {
            throw new IOException("Недопустимый путь файла");
        }
        Files.deleteIfExists(target);
    }

    @Override
    public boolean isRemote() {
        return false;
    }

    @Override
    public String describe() {
        return "локальная папка " + base;
    }

    private Path resolve(String key) throws IOException {
        Path file = base.resolve(key).normalize();
        if (!file.startsWith(base) || file.equals(base)) {
            throw new IOException("Недопустимый путь файла");
        }
        return file;
    }
}
