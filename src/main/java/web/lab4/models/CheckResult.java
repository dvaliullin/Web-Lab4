package web.lab4.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CheckResult {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final BigDecimal x;
    private final BigDecimal y;
    private final BigDecimal r;
    private final boolean hit;
    private final String timestamp;
    private final long executionTimeNanos;

    public CheckResult(BigDecimal x, BigDecimal y, BigDecimal r, boolean hit, long executionTimeNanos) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.timestamp = LocalDateTime.now().format(FORMATTER);
        this.executionTimeNanos = executionTimeNanos;
    }

    public BigDecimal getX() {
        return x;
    }

    public BigDecimal getY() {
        return y;
    }

    public BigDecimal getR() {
        return r;
    }

    public boolean isHit() {
        return hit;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    public String getStatusText() {
        return hit ? "Попадание" : "Промах";
    }

    public String getStatusCssClass() {
        return hit ? "hit" : "miss";
    }
}
