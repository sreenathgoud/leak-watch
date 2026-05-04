package com.leakwatch;

public record LeakFinding(
        String typeName,
        long survivingCount,
        long estimatedRetainedBytes,
        String sampleCallSite,
        String reason
) {
}
