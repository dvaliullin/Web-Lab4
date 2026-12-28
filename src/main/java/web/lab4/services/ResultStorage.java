package web.lab4.services;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import web.lab4.models.CheckResult;
import web.lab4.models.Statistics;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class ResultStorage {
    private final List<CheckResult> results = new ArrayList<>();
    private LocalDateTime lastClearedAt;

    public synchronized void add(@NonNull CheckResult result) {
        results.add(0, Objects.requireNonNull(result, "result"));
    }

    public synchronized void addAll(@NonNull List<CheckResult> newResults) {
        Objects.requireNonNull(newResults, "newResults");
        for (CheckResult result : newResults) {
            results.add(0, Objects.requireNonNull(result, "result"));
        }
    }

    public synchronized List<CheckResult> getResults() {
        return List.copyOf(results);
    }

    public synchronized Statistics getStatistics() {
        int hits = 0;
        for (CheckResult result : results) {
            if (result.isHit()) {
                hits++;
            }
        }
        return new Statistics(results.size(), hits, results.size() - hits, lastClearedAt);
    }

    public synchronized void clear() {
        results.clear();
        lastClearedAt = LocalDateTime.now();
    }
}
