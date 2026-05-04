package com.leakwatch;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class LeakWatchMonitor {
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final Map<Long, TrackedAllocation> allocations = new ConcurrentHashMap<>();
    private final MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();

    public long track(Object object, long estimatedSizeBytes, String callSite) {
        long id = idGenerator.getAndIncrement();
        allocations.put(id, new TrackedAllocation(id, object, estimatedSizeBytes, callSite));
        return id;
    }

    public MemorySnapshot captureSnapshot() {
        pruneCollected();
        long live = allocations.values().stream().filter(TrackedAllocation::isAlive).count();
        return new MemorySnapshot(
                Instant.now(),
                memoryMXBean.getHeapMemoryUsage().getUsed(),
                memoryMXBean.getHeapMemoryUsage().getCommitted(),
                memoryMXBean.getNonHeapMemoryUsage().getUsed(),
                live,
                allocations.size(),
                totalGcCollections(),
                totalGcTimeMs()
        );
    }

    public LeakReport analyze(MemorySnapshot start, MemorySnapshot end, long minRetainedBytes, int topN) {
        pruneCollected();

        Map<String, Aggregate> byType = new HashMap<>();
        for (TrackedAllocation allocation : allocations.values()) {
            if (!allocation.isAlive()) {
                continue;
            }
            Aggregate aggregate = byType.computeIfAbsent(allocation.typeName(), key -> new Aggregate());
            aggregate.count++;
            aggregate.bytes += Math.max(0, allocation.estimatedSizeBytes());
            if (aggregate.sampleCallSite == null) {
                aggregate.sampleCallSite = allocation.callSite();
            }
        }

        List<LeakFinding> findings = byType.entrySet().stream()
                .filter(entry -> entry.getValue().bytes >= minRetainedBytes)
                .sorted(Comparator.comparingLong((Map.Entry<String, Aggregate> entry) -> entry.getValue().bytes).reversed())
                .limit(topN)
                .map(entry -> {
                    Aggregate aggregate = entry.getValue();
                    return new LeakFinding(
                            entry.getKey(),
                            aggregate.count,
                            aggregate.bytes,
                            aggregate.sampleCallSite,
                            "Objects remained strongly reachable between snapshots"
                    );
                })
                .toList();

        return new LeakReport(
                start,
                end,
                Duration.between(start.capturedAt(), end.capturedAt()),
                end.heapUsedBytes() - start.heapUsedBytes(),
                end.liveTrackedObjects() - start.liveTrackedObjects(),
                findings
        );
    }

    public void forceGc() {
        System.gc();
    }

    private void pruneCollected() {
        List<Long> dead = new ArrayList<>();
        allocations.forEach((id, tracked) -> {
            if (!tracked.isAlive()) {
                dead.add(id);
            }
        });
        dead.forEach(allocations::remove);
    }

    private long totalGcCollections() {
        long total = 0;
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            long count = gcBean.getCollectionCount();
            if (count > 0) {
                total += count;
            }
        }
        return total;
    }

    private long totalGcTimeMs() {
        long total = 0;
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            long time = gcBean.getCollectionTime();
            if (time > 0) {
                total += time;
            }
        }
        return total;
    }

    private static final class Aggregate {
        private long count;
        private long bytes;
        private String sampleCallSite;
    }
}
