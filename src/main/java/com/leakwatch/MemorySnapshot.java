package com.leakwatch;

import java.time.Instant;

public record MemorySnapshot(
        Instant capturedAt,
        long heapUsedBytes,
        long heapCommittedBytes,
        long nonHeapUsedBytes,
        long liveTrackedObjects,
        long totalTrackedObjects,
        long gcCollections,
        long gcCollectionTimeMs
) {
}
