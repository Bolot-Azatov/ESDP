package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UploadedCoverController.class)
@Import(LocalFileStorageTestConfig.class)
@TestPropertySource(properties = "app.upload-dir=target/test-uploads")
class UploadedCoverControllerTest extends ControllerTestBase {

    private static final String NAME = "123e4567-e89b-12d3-a456-426614174000";

    @BeforeAll
    static void createCovers() throws Exception {
        Path covers = Path.of("target/test-uploads/covers");
        Files.createDirectories(covers);
        Files.write(covers.resolve(NAME + ".png"), new byte[]{1, 2, 3});
        Files.write(covers.resolve(NAME + ".jpg"), new byte[]{4, 5});
        Files.write(covers.resolve(NAME + ".webp"), new byte[]{6});
    }

    @Test
    void guestGetsPngCover() throws Exception {
        mockMvc.perform(get("/uploads/covers/" + NAME + ".png"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().bytes(new byte[]{1, 2, 3}));
    }

    @Test
    void coverIsCachedForAYear() throws Exception {
        mockMvc.perform(get("/uploads/covers/" + NAME + ".png"))
                .andExpect(header().string("Cache-Control", "max-age=31536000, public, immutable"));
    }

    @Test
    void jpgAndWebpHaveRightType() throws Exception {
        mockMvc.perform(get("/uploads/covers/" + NAME + ".jpg"))
                .andExpect(content().contentType("image/jpeg"));
        mockMvc.perform(get("/uploads/covers/" + NAME + ".webp"))
                .andExpect(content().contentType("image/webp"));
    }

    @Test
    void wrongNameGets404() throws Exception {
        mockMvc.perform(get("/uploads/covers/secret.png"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/uploads/covers/" + NAME + ".exe"))
                .andExpect(status().isNotFound());
    }

    @Test
    void missingFileGets404() throws Exception {
        mockMvc.perform(get("/uploads/covers/" + NAME.replace('1', '9') + ".png"))
                .andExpect(status().isNotFound());
    }

    @Test
    void contentVariantIsServedAndUnknownSuffixIsNot() throws Exception {
        Path folder = Files.createDirectories(Path.of("target/test-uploads/content"));
        Files.write(folder.resolve(NAME + "-480w.png"), new byte[]{7});

        mockMvc.perform(get("/uploads/content/" + NAME + "-480w.png"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "max-age=31536000, public, immutable"))
                .andExpect(content().bytes(new byte[]{7}));
        mockMvc.perform(get("/uploads/content/" + NAME + "-123w.png"))
                .andExpect(status().isNotFound());
    }

    @Test
    void coverHasCorrectCacheControl() throws Exception {
        mockMvc.perform(get("/uploads/covers/" + NAME + ".png"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(header().string(
                        "Cache-Control",
                        "max-age=31536000, public, immutable"
                ))
                .andExpect(header().string(
                        "X-Content-Type-Options",
                        "nosniff"
                ));
    }

    @Test
    void contentVariantHasCorrectCacheControl() throws Exception {
        Path folder = Files.createDirectories(
                Path.of("target/test-uploads/content")
        );

        Files.write(
                folder.resolve(NAME + "-480w.png"),
                new byte[]{7}
        );

        mockMvc.perform(get(
                        "/uploads/content/" + NAME + "-480w.png"
                ))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(header().string(
                        "Cache-Control",
                        "max-age=31536000, public, immutable"
                ));
    }
}
