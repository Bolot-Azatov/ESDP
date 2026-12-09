package org.test.esdp.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VideoUrlsTest {

    @Test
    void embedLinksAreKept() {
        assertEquals("https://www.youtube.com/embed/aqz-KE-bpKQ",
                VideoUrls.normalize("https://www.youtube.com/embed/aqz-KE-bpKQ"));
        assertEquals("https://www.youtube-nocookie.com/embed/aqz-KE-bpKQ",
                VideoUrls.normalize("https://www.youtube-nocookie.com/embed/aqz-KE-bpKQ"));
        assertEquals("https://player.vimeo.com/video/76979871",
                VideoUrls.normalize("https://player.vimeo.com/video/76979871"));
    }

    @Test
    void usualLinksBecomeEmbed() {
        assertEquals("https://www.youtube.com/embed/aqz-KE-bpKQ",
                VideoUrls.normalize("https://youtu.be/aqz-KE-bpKQ"));
        assertEquals("https://www.youtube.com/embed/aqz-KE-bpKQ",
                VideoUrls.normalize("https://www.youtube.com/watch?v=aqz-KE-bpKQ&t=10s"));
        assertEquals("https://www.youtube.com/embed/aqz-KE-bpKQ",
                VideoUrls.normalize("https://m.youtube.com/watch?feature=share&v=aqz-KE-bpKQ"));
        assertEquals("https://player.vimeo.com/video/76979871",
                VideoUrls.normalize("https://vimeo.com/76979871"));
    }

    @Test
    void dangerousOrForeignLinksAreRejected() {
        assertNull(VideoUrls.normalize("javascript:alert(1)"));
        assertNull(VideoUrls.normalize("http://www.youtube.com/embed/aqz-KE-bpKQ"));
        assertNull(VideoUrls.normalize("https://evil.example.com/embed/aqz-KE-bpKQ"));
        assertNull(VideoUrls.normalize("https://youtube.com.evil.example/embed/aqz-KE-bpKQ"));
        assertNull(VideoUrls.normalize("https://www.youtube.com/embed/<script>"));
        assertNull(VideoUrls.normalize("data:text/html,hi"));
        assertNull(VideoUrls.normalize("https://user@www.youtube.com/embed/aqz-KE-bpKQ"));
    }

    @Test
    void emptyValueIsAllowed() {
        assertTrue(VideoUrls.isAllowed(null));
        assertTrue(VideoUrls.isAllowed(" "));
        assertFalse(VideoUrls.isAllowed("javascript:alert(1)"));
    }
}
