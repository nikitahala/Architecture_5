package ru.mirea.tracker.domain;

import java.time.Duration;
import java.time.Instant;

public record Session(String task, Instant start, Instant end) {
    public Session {
        if (end.isBefore(start)) throw new IllegalArgumentException("Конец раньше начала");
    }

    public Duration overlap(Instant from, Instant until) {
        Instant left = start.isAfter(from) ? start : from;
        Instant right = end.isBefore(until) ? end : until;
        return right.isAfter(left) ? Duration.between(left, right) : Duration.ZERO;
    }
}
