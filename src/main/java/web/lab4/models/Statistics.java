package web.lab4.models;

import java.time.LocalDateTime;

public class Statistics {
    private final int total;
    private final int hits;
    private final int misses;
    private final LocalDateTime lastClearedAt;

    public Statistics(int total, int hits, int misses, LocalDateTime lastClearedAt) {
        this.total = total;
        this.hits = hits;
        this.misses = misses;
        this.lastClearedAt = lastClearedAt;
    }

    public int getTotal() {
        return total;
    }

    public int getHits() {
        return hits;
    }

    public int getMisses() {
        return misses;
    }

    public LocalDateTime getLastClearedAt() {
        return lastClearedAt;
    }
}
