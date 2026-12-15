package ru.mirea.tracker.service;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import ru.mirea.tracker.domain.Session;
import ru.mirea.tracker.report.*;

public final class Tracker {
    private final Clock clock;
    private final List<Session> history = new ArrayList<>();
    private String active;
    private Instant started;

    public Tracker(Clock clock) { this.clock = Objects.requireNonNull(clock); }

    private Instant now() { return clock.instant().truncatedTo(ChronoUnit.SECONDS); }

    public synchronized void start(String name) {
        if (active != null) throw new IllegalStateException("Уже запущено: " + active);
        String task = name.strip();
        if (task.isBlank() || task.codePointCount(0, task.length()) > 100)
            throw new IllegalArgumentException("Название должно содержать от 1 до 100 символов");
        started = now();
        active = task;
    }

    public synchronized Session stop() {
        if (active == null) throw new IllegalStateException("Нет активного таймера");
        var session = new Session(active, started, now());
        history.add(session);
        active = null;
        return session;
    }

    public synchronized String report(ReportQuery query, ReportFormat format) throws IOException {
        Map<String, Long> rows = new LinkedHashMap<>();
        for (Session entry : history) {
            if (query.task() != null && !query.task().equals(entry.task())) continue;
            long seconds = entry.overlap(query.from(), query.until()).getSeconds();
            if (seconds > 0) rows.merge(entry.task(), seconds, Long::sum);
        }
        return format.render(query, Collections.unmodifiableMap(rows));
    }
}
