package ru.mirea.tracker;

import java.time.Instant;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.mirea.tracker.domain.Session;
import static org.junit.jupiter.api.Assertions.*;

class SessionTest {
    private final Instant t = Instant.EPOCH;

    @ParameterizedTest
    @CsvSource({"0,0","0,1","1,0","-5,10","10,5","5,5"})
    void boundaries(int start, int end) {
        if (start > end) {
            assertThrows(IllegalArgumentException.class,
                    () -> new Session("A", t.plusSeconds(start), t.plusSeconds(end)));
        } else {
            var s = new Session("A", t.plusSeconds(start), t.plusSeconds(end));
            assertEquals(end - start, s.overlap(s.start(), s.end()).toSeconds());
        }
    }

    @ParameterizedTest
    @CsvSource({"-10,0,0","10,20,0","-5,5,5","6,14,4","2,9,7","-2,12,10","0,10,10"})
    void overlap(int from, int until, long expected) {
        var s = new Session("A", t, t.plusSeconds(10));
        assertEquals(expected, s.overlap(t.plusSeconds(from), t.plusSeconds(until)).toSeconds());
    }
}
