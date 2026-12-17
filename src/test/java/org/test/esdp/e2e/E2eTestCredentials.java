package org.test.esdp.e2e;

/** Test-only accounts. Never use in production. */
public final class E2eTestCredentials {
    private E2eTestCredentials() {}

    public static final String PASSWORD = "e2e-pass-123";
    public static final String STUDENT = "e2e-student@test.local";
    public static final String CURATOR = "e2e-curator@test.local";
    public static final String ADMIN = "e2e-admin@test.local";
    public static final String COURSE_TITLE = "E2E Test Course";
    public static final String CATEGORY_CODE = "e2e-test";
}
