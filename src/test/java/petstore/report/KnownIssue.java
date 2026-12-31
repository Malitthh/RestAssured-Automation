package petstore.report;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a test for a fault that the Petstore has today. The test still says what should happen. While its check fails
 * it is reported as skipped, and once the fault is fixed it fails, so the mark can't be forgotten.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface KnownIssue {
    /** The number of the bug report in docs/TEST-STRATEGY.md, for example KI-1. */
    String value();
}
