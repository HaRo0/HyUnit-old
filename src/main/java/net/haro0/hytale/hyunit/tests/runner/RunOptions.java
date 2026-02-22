package net.haro0.hytale.hyunit.tests.runner;

import lombok.Builder;
import lombok.Data;

/**
 * Configuration options for test execution.
 */
@Data
@Builder
public class RunOptions {

    @Builder.Default
    private String nameFilter = null;

    @Builder.Default
    private boolean onlyFailed = false;

    @Builder.Default
    private boolean noInstance = false;

    @Builder.Default
    private boolean serial = false;

    public static RunOptions defaults() {
        return RunOptions.builder().build();
    }
}

