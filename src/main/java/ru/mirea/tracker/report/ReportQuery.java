package ru.mirea.tracker.report;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public record ReportQuery(Instant from, Instant until, String task) {
    public ReportQuery {
        if (!from.isBefore(until)) throw new IllegalArgumentException("Проверьте границы периода");
    }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private LocalDate first, last;
        private ZoneId zone = ZoneId.systemDefault();
        private String task;

        public Builder dates(LocalDate first, LocalDate last) {
            this.first = first;
            this.last = last;
            return this;
        }

        public Builder zone(ZoneId zone) { this.zone = zone; return this; }
        public Builder task(String name) { task = name; return this; }

        public ReportQuery build() {
            if (first == null || last == null) throw new IllegalArgumentException("Задайте обе даты");
            return new ReportQuery(first.atStartOfDay(zone).toInstant(),
                    last.plusDays(1).atStartOfDay(zone).toInstant(), task);
        }
    }
}
