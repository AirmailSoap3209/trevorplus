package com.trevorplus.entities;

import java.util.Objects;

/**
 * Remembers the quest mob between scans. A scan that finds nothing keeps the last target as a stale
 * "last known location" instead of forgetting it, and a mob is announced only the first time it is
 * found in a quest, not every time it is found again. A different quest (or none) starts over.
 *
 * @param <T> the target type (kept generic so this stays plain Java and testable)
 */
public final class TargetMemory<T> {
    private Object questKey;
    private T target;
    private boolean live, announced;
    private long lastSeenMs;

    /** Feed one scan. @param questKey identifies the quest, null when there is none; found is null on a miss. */
    public void update(Object questKey, T found, long nowMs) {
        if (questKey == null || !Objects.equals(questKey, this.questKey)) {
            reset();
            this.questKey = questKey;
        }
        if (questKey == null) return;
        if (found != null) {
            target = found;
            live = true;
            lastSeenMs = nowMs;
        } else {
            live = false;          // keep the last target as the last known location
        }
    }

    /** True once per quest: the first scan that found the mob. Calling it uses the announcement up. */
    public boolean takeAnnouncement() {
        if (!live || announced) return false;
        announced = true;
        return true;
    }

    /** Swaps the remembered last known target (e.g. for a frozen copy); ignored while live or empty. */
    public void replaceStale(T frozen) {
        if (!live && target != null && frozen != null) target = frozen;
    }

    /** The live target or the last known one; null before the mob was found in this quest. */
    public T target() { return target; }

    /** False while target() is only the last known location. */
    public boolean live() { return live; }

    public long lastSeenMs() { return lastSeenMs; }

    public void reset() {
        questKey = null;
        target = null;
        live = false;
        announced = false;
        lastSeenMs = 0;
    }
}
