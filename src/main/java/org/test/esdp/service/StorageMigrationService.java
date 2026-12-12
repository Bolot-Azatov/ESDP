package org.test.esdp.service;

import java.util.List;

public interface StorageMigrationService {

    boolean prepareStorage();

    MigrationResult migrateLocalFiles();

    List<String> findMissingFiles();

    record MigrationResult(int copied, int skipped, int failed) {
    }
}
