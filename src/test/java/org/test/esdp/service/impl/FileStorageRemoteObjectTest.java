package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.test.esdp.service.ObjectStorage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class FileStorageRemoteObjectTest {

    @Test
    void uploadsOptimizedImagesAndDeletesOriginalAndVariants() throws Exception {
        MemoryStorage remote = new MemoryStorage();
        FileStorageServiceImpl service = new FileStorageServiceImpl(mock(MessageSource.class), remote);

        BufferedImage image = new BufferedImage(2000, 1000, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(image, "png", png);

        String key = service.save(new MockMultipartFile(
                "file", "large.png", "image/png", png.toByteArray()), "content");

        String variant480 = key.replace(".png", "-480w.png");
        String variant960 = key.replace(".png", "-960w.png");
        assertEquals(1600, ImageIO.read(new ByteArrayInputStream(remote.data.get(key))).getWidth());
        assertEquals(480, ImageIO.read(new ByteArrayInputStream(remote.data.get(variant480))).getWidth());
        assertEquals(960, ImageIO.read(new ByteArrayInputStream(remote.data.get(variant960))).getWidth());

        service.delete("/uploads/" + key);
        assertFalse(remote.data.containsKey(key));
        assertFalse(remote.data.containsKey(variant480));
        assertFalse(remote.data.containsKey(variant960));
    }

    private static class MemoryStorage implements ObjectStorage {
        final Map<String, byte[]> data = new HashMap<>();

        @Override public void prepare() {}
        @Override public void put(String key, InputStream content, long size, String type) throws IOException {
            data.put(key, content.readAllBytes());
        }
        @Override public Optional<Resource> get(String key) {
            return Optional.ofNullable(data.get(key)).map(ByteArrayResource::new);
        }
        @Override public boolean exists(String key) { return data.containsKey(key); }
        @Override public void delete(String key) { data.remove(key); }
        @Override public boolean isRemote() { return true; }
        @Override public String describe() { return "test-remote"; }
    }
}
