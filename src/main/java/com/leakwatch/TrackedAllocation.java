package com.leakwatch;

import java.lang.ref.WeakReference;
import java.time.Instant;
import java.util.Objects;

public final class TrackedAllocation {
    private final long id;
    private final String typeName;
    private final long estimatedSizeBytes;
    private final Instant createdAt;
    private final String creationThread;
    private final String callSite;
    private final WeakReference<Object> reference;

    public TrackedAllocation(long id, Object target, long estimatedSizeBytes, String callSite) {
        this.id = id;
        this.typeName = target.getClass().getName();
        this.estimatedSizeBytes = estimatedSizeBytes;
        this.createdAt = Instant.now();
        this.creationThread = Thread.currentThread().getName();
        this.callSite = Objects.requireNonNullElse(callSite, "unknown");
        this.reference = new WeakReference<>(target);
    }

    public long id() { return id; }
    public String typeName() { return typeName; }
    public long estimatedSizeBytes() { return estimatedSizeBytes; }
    public Instant createdAt() { return createdAt; }
    public String creationThread() { return creationThread; }
    public String callSite() { return callSite; }
    public boolean isAlive() { return reference.get() != null; }
}
