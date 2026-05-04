package com.leakwatch;

public final class ReportPrinter {
    private ReportPrinter() {
    }

    public static String toText(LeakReport report) {
        StringBuilder builder = new StringBuilder();
        builder.append("=== LeakWatch Report ===\n");
        builder.append("Duration: ").append(report.duration()).append('\n');
        builder.append("Heap growth: ").append(report.heapGrowthBytes()).append(" bytes\n");
        builder.append("Live tracked objects delta: ").append(report.trackedLiveDelta()).append('\n');
        builder.append("Potential leaks: ").append(report.findings().size()).append("\n\n");

        if (report.findings().isEmpty()) {
            builder.append("No suspicious retained object groups found.\n");
        } else {
            for (int i = 0; i < report.findings().size(); i++) {
                LeakFinding finding = report.findings().get(i);
                builder.append(i + 1)
                        .append(") ")
                        .append(finding.typeName())
                        .append(" | count=")
                        .append(finding.survivingCount())
                        .append(" | estBytes=")
                        .append(finding.estimatedRetainedBytes())
                        .append(" | callSite=")
                        .append(finding.sampleCallSite())
                        .append("\n   reason: ")
                        .append(finding.reason())
                        .append("\n");
            }
        }
        return builder.toString();
    }
}
