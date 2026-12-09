package org.test.esdp;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class MigrationsListedTest {

    private static final Path CHANGELOG = Path.of("src/main/resources/db/changelog");

    @Test
    void everyMigrationFileIsIncludedInMasterChangelog() throws IOException {
        String master = Files.readString(CHANGELOG.resolve("db.changelog-master.yaml"));
        List<String> missing;
        try (Stream<Path> files = Files.list(CHANGELOG.resolve("migrations"))) {
            missing = files.map(file -> "db/changelog/migrations/" + file.getFileName())
                    .filter(file -> !master.contains("file: " + file))
                    .sorted()
                    .toList();
        }
        assertThat(missing).isEmpty();
    }
}
