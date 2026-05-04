package com.leakwatch;

import java.time.Duration;
import java.util.List;

public record LeakReport(
        MemorySnapshot start,
        MemorySnapshot end,
        Duration duration,
        long heapGrowthBytes,
        long trackedLiveDelta,
        List<LeakFinding> findings
) {
    public boolean hasPotentialLeaks() {
        return !findings.isEmpty();
    }
}
