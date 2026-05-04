package com.leakwatch;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeakWatchMonitorTest {

    @Test
    void shouldReportPotentialLeakWhenObjectsRemainRetained() throws InterruptedException {
        LeakWatchMonitor monitor = new LeakWatchMonitor();
        MemorySnapshot start = monitor.captureSnapshot();

        List<byte[]> retained = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            byte[] payload = new byte[8 * 1024];
            retained.add(payload);
            monitor.track(payload, payload.length, "test-retained");
        }

        monitor.forceGc();
        Thread.sleep(100);

        MemorySnapshot end = monitor.captureSnapshot();
        LeakReport report = monitor.analyze(start, end, 100_000, 5);

        assertTrue(report.hasPotentialLeaks());
    }

    @Test
    void shouldNotReportLeakWhenAllocationsAreCollectable() throws InterruptedException {
        LeakWatchMonitor monitor = new LeakWatchMonitor();
        MemorySnapshot start = monitor.captureSnapshot();

        for (int i = 0; i < 100; i++) {
            byte[] payload = new byte[8 * 1024];
            monitor.track(payload, payload.length, "test-ephemeral");
        }

        monitor.forceGc();
        Thread.sleep(100);

        MemorySnapshot end = monitor.captureSnapshot();
        LeakReport report = monitor.analyze(start, end, 100_000, 5);

        assertFalse(report.hasPotentialLeaks());
    }
}
