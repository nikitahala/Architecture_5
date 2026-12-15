package ru.mirea.tracker;

import java.time.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ru.mirea.tracker.report.*;
import ru.mirea.tracker.service.Tracker;

public class TrackerIntegrationTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 15);
    private Instant time = Instant.parse("2026-12-15T23:50:00Z");
    private final Tracker tracker = new Tracker(new Clock() {
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(time, zone); }
        public Instant instant() { return time; }
    });

    private ReportQuery day(LocalDate d) {
        return ReportQuery.builder().dates(d, d).zone(ZoneOffset.UTC).build();
    }

    @Test public void midnight() throws Exception {
        tracker.start("Код");
        time = time.plusSeconds(1800);
        tracker.stop();
        assertTrue(tracker.report(day(DAY), ReportFormat.TEXT).contains("Итого: 600 с"));
        assertTrue(tracker.report(day(DAY.plusDays(1)), ReportFormat.TEXT).contains("Итого: 1200 с"));
    }

    @Test public void doubleStart() {
        tracker.start("A");
        assertThrows(IllegalStateException.class, () -> tracker.start("B"));
        assertEquals("A", tracker.stop().task());
    }

    @Test public void invalidInput() {
        assertThrows(IllegalArgumentException.class, () -> tracker.start("  "));
        assertThrows(IllegalArgumentException.class, () -> tracker.start("a".repeat(101)));
        assertThrows(IllegalStateException.class, tracker::stop);
    }

    @Test public void periodValidation() {
        assertThrows(IllegalArgumentException.class,
                () -> ReportQuery.builder().dates(DAY.plusDays(1), DAY).build());
    }

    @Test public void breakAndCsv() throws Exception {
        for (int i = 0; i < 2; i++) {
            tracker.start("A,B");
            time = time.plusSeconds(45);
            tracker.stop();
            time = time.plusSeconds(10);
        }
        tracker.start("C");
        time = time.plusSeconds(20);
        assertTrue(tracker.report(day(DAY), ReportFormat.TEXT).contains("Итого: 90 с"));
        String csv = tracker.report(day(DAY), ReportFormat.CSV);
        assertTrue(csv.contains("\"A,B\""));
        assertTrue(csv.strip().endsWith(",90"));
    }
}
