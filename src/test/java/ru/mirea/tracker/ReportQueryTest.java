package ru.mirea.tracker;

import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import ru.mirea.tracker.report.ReportQuery;
import static org.junit.jupiter.api.Assertions.*;

class ReportQueryTest {
    @ParameterizedTest
    @CsvSource({"2026-03-29,Europe/Berlin,23,A","2026-10-25,Europe/Berlin,25,B",
        "2024-02-29,UTC,24,Код","2026-01-01,Europe/Moscow,24,Тест",
        "2026-12-31,Asia/Kolkata,24,Работа","2025-03-01,America/New_York,24,Review"})
    void calendar(String date, String id, long hours, String task) {
        var day = LocalDate.parse(date);
        var zone = ZoneId.of(id);
        var q = ReportQuery.builder().zone(zone).dates(day, day).task(task).build();
        assertEquals(task, q.task());
        assertEquals(day.atStartOfDay(zone).toInstant(), q.from());
        assertEquals(hours, Duration.between(q.from(), q.until()).toHours());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1,-2,-7,-31,-365})
    void reversed(int offset) {
        var d = LocalDate.of(2026,1,1);
        assertThrows(IllegalArgumentException.class,
                () -> ReportQuery.builder().dates(d, d.plusDays(offset)).build());
    }
}
