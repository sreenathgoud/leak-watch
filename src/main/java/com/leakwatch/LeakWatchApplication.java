package com.leakwatch;

import java.util.ArrayList;
import java.util.List;

public class LeakWatchApplication {
    public static void main(String[] args) throws InterruptedException {
        LeakWatchMonitor monitor = new LeakWatchMonitor();

        MemorySnapshot start = monitor.captureSnapshot();

        runHealthyWorkload(monitor);
        runLeakyWorkload(monitor);

        monitor.forceGc();
        Thread.sleep(250);

        MemorySnapshot end = monitor.captureSnapshot();
        LeakReport report = monitor.analyze(start, end, 1_000_000, 10);

        System.out.println(ReportPrinter.toText(report));
    }

    private static void runHealthyWorkload(LeakWatchMonitor monitor) {
        for (int i = 0; i < 2_000; i++) {
            byte[] transientBuffer = new byte[1024];
            monitor.track(transientBuffer, transientBuffer.length, "healthy-workload");
        }
    }

    private static void runLeakyWorkload(LeakWatchMonitor monitor) {
        List<byte[]> leakContainer = new ArrayList<>();
        for (int i = 0; i < 300; i++) {
            byte[] retained = new byte[8 * 1024];
            leakContainer.add(retained);
            monitor.track(retained, retained.length, "leaky-workload");
        }

        GlobalRetainer.RETAINED = leakContainer;
    }

    private static final class GlobalRetainer {
        private static Object RETAINED;
    }
}
