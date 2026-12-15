package ru.mirea.tracker;

import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import ru.mirea.tracker.service.Tracker;
import ru.mirea.tracker.report.*;
import static org.junit.jupiter.api.Assertions.*;

class TimerTest {
    private Instant time = Instant.EPOCH;
    private final Tracker tracker = new Tracker(new Clock() {
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId z) { return Clock.fixed(time, z); }
        public Instant instant() { return time; }
    });

    @ParameterizedTest
    @ValueSource(ints = {0,1,2,99,100,101,200})
    void start(int size) {
        String task = "я".repeat(size);
        if (size == 0 || size > 100)
            assertThrows(IllegalArgumentException.class, () -> tracker.start(task));
        else {
            tracker.start(" " + task + " ");
            assertEquals(task, tracker.stop().task());
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0,1,60,3600,86400,172800})
    void stop(int seconds) {
        tracker.start("A");
        time = time.plusSeconds(seconds);
        var session = tracker.stop();
        assertEquals(Instant.EPOCH, session.start());
        assertEquals(time, session.end());
        assertThrows(IllegalStateException.class, tracker::stop);
    }

    @ParameterizedTest
    @CsvSource({"0,10,A,10","0,30,B,10","0,30,,20","5,22,,7","10,20,,0","0,30,C,0","30,40,,0"})
    void report(int from, int until, String filter, int expected) throws Exception {
        for (String name : new String[]{"A","B"}) {
            tracker.start(name);
            time = time.plusSeconds(10);
            tracker.stop();
            time = time.plusSeconds(10);
        }
        var q = new ReportQuery(Instant.ofEpochSecond(from), Instant.ofEpochSecond(until), filter);
        assertTrue(tracker.report(q, ReportFormat.TEXT).endsWith("Итого: " + expected + " с\n"));
    }
}
