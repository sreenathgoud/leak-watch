# LeakWatch: Memory Leak Detection and Analysis Tool

LeakWatch is a Java-based diagnostic tool that detects potential memory leaks by tracking object allocations, comparing object survival between snapshots, and reporting suspicious retention patterns.

## Features

- Track runtime object allocations with metadata (type, estimated size, call site, thread).
- Capture memory snapshots (heap usage, non-heap usage, GC counters, tracked object counts).
- Detect suspicious retained object groups between snapshot windows.
- Generate textual leak-analysis reports with ranked findings.
- Includes a demo workload that simulates both healthy allocations and a leak.

## Project structure

- `LeakWatchMonitor`: core tracker + snapshot + analysis engine.
- `TrackedAllocation`: tracked object metadata and weak-reference lifecycle state.
- `MemorySnapshot`: JVM memory/GC snapshot model.
- `LeakReport` + `LeakFinding`: analysis output model.
- `ReportPrinter`: text report formatter.
- `LeakWatchApplication`: runnable demo.

## Requirements

- Java 17+
- Maven 3.9+

## Run tests

```bash
mvn test
```

## Run demo

```bash
mvn -q exec:java
```

Example output:

```text
=== LeakWatch Report ===
Duration: PT0.3S
Heap growth: 123456 bytes
Live tracked objects delta: 300
Potential leaks: 1

1) [B | count=300 | estBytes=2457600 | callSite=leaky-workload
   reason: Objects remained strongly reachable between snapshots
```

## How detection works

1. Capture baseline snapshot (T1).
2. Track allocations during workload execution.
3. Trigger GC and capture snapshot (T2).
4. Remove collected allocations from tracking.
5. Group still-live allocations by type.
6. Flag groups above configured retained-byte threshold.
7. Emit report for developer debugging.
