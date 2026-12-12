package org.test.esdp.config;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class TinyMceCspTest {

    @Test
    void jsdelivrIsNotAllowedAsAnUnrestrictedScriptSource() throws Exception {
        Field field = SecurityConfig.class.getDeclaredField("CONTENT_SECURITY_POLICY");
        field.setAccessible(true);
        String policy = (String) field.get(null);
        String scripts = Arrays.stream(policy.split(";"))
                .map(String::trim)
                .filter(d -> d.startsWith("script-src "))
                .findFirst()
                .orElseThrow();

        assertTrue(scripts.contains("'self'"));
        assertFalse(scripts.contains("cdn.jsdelivr.net"), "Scripts must not be loaded from jsdelivr");
        assertFalse(scripts.contains("tinymce@"), "TinyMCE must use local scripts");
    }

    @Test
    void bootstrapScriptIsBundled() {
        assertNotNull(getClass().getClassLoader().getResource("static/js/vendor/bootstrap/bootstrap.bundle.min.js"));
    }

    @Test
    void allRequiredTinyMceAssetsAreBundled() {
        String base = "static/js/vendor/tinymce/";
        for (String name : new String[] {
                "tinymce.min.js",
                "themes/silver/theme.min.js",
                "models/dom/model.min.js",
                "icons/default/icons.min.js",
                "skins/ui/oxide/skin.min.css",
                "langs/ru.js",
                "plugins/lists/plugin.min.js",
                "plugins/link/plugin.min.js",
                "plugins/image/plugin.min.js",
                "plugins/table/plugin.min.js",
                "plugins/code/plugin.min.js",
                "plugins/fullscreen/plugin.min.js"
        }) {
            assertNotNull(getClass().getClassLoader().getResource(base + name),
                    "Missing local TinyMCE asset: " + base + name
                            + " (run tools/setup-tinymce.ps1 first)");
        }
    }
}
